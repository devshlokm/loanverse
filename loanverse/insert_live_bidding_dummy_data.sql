-- =============================================
-- Dummy data for testing LIVE BIDDING
-- Run this AFTER the main Postgres_SQL_Script.sql (tables + branch data exist).
-- Uses one existing branch; creates 1 bank user, 1 customer, collateral, live auction,
-- approved application, and optional initial bid.
-- =============================================

-- 1) Bank user (auction creator) – use a unique email/phone
INSERT INTO users (first_name, middle_name, last_name, email, phone, password_hashed, role, reset_password, status)
VALUES (
  'Live', 'Auction', 'Officer',
  'live_auction_officer@loanverse.test',
  '9999999901',
  '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW',  -- bcrypt for "password"
  'loan_officer',
  false,
  true
)
ON CONFLICT (email) DO NOTHING;

-- 2) Customer user (bidder) – use a unique email/phone
INSERT INTO users (first_name, middle_name, last_name, email, phone, password_hashed, role, reset_password, status)
VALUES (
  'Live', 'Bidder', 'Customer',
  'live_bidder_customer@loanverse.test',
  '9999999902',
  '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW',  -- bcrypt for "password"
  'customer',
  false,
  true
)
ON CONFLICT (email) DO NOTHING;

-- 3) Address for customer profile
INSERT INTO address (address_line_1, address_line_2, pincode, city, state)
VALUES ('123 Live Test Lane', 'Block A', '400001', 'Mumbai', 'Maharashtra')
ON CONFLICT DO NOTHING;

-- Get IDs (use subqueries in following inserts)
-- We'll use variables via a DO block for readability, or repeat subqueries. Using CTE/insert with select.

-- 4) Customer profile for the bidder (pan, aadhar format required; use unique dummy values to avoid conflicts)
INSERT INTO customer_profile (user_id, date_of_birth, pan, aadhar, address_id, updated_at)
SELECT
  u.user_id,
  '1990-01-15'::date,
  'LIVED1234E',
  '900009990001',
  (SELECT address_id FROM address WHERE pincode = '400001' AND city = 'Mumbai' LIMIT 1),
  NOW()
FROM users u
WHERE u.email = 'live_bidder_customer@loanverse.test'
  AND NOT EXISTS (SELECT 1 FROM customer_profile cp WHERE cp.user_id = u.user_id)
ON CONFLICT (user_id) DO NOTHING;

-- 5) Collateral (eligible for auction) – owned by the customer, one branch
INSERT INTO collateral (user_id, status, collateral_type, valuation, updated_last, created_at, branch_id, valuation_document, rate, unit)
SELECT
  u.user_id,
  'eligible_for_auction',
  'property',
  500000.00,
  NOW(),
  NOW(),
  (SELECT branch_id FROM branch LIMIT 1),
  'dummy-valuation-doc',
  12.5,
  'Lac'
FROM users u
WHERE u.email = 'live_bidder_customer@loanverse.test'
  AND NOT EXISTS (
    SELECT 1 FROM collateral c
    WHERE c.user_id = u.user_id AND c.status = 'eligible_for_auction'
    LIMIT 1
  )
LIMIT 1;

-- 6) Auction, task, approved application, and optional initial bid (all in one block)
DO $$
DECLARE
  v_branch_id    BIGINT;
  v_bank_uid     BIGINT;
  v_cust_uid     BIGINT;
  v_coll_id      BIGINT;
  v_task_id      BIGINT;
  v_auction_id   BIGINT;
  v_app_id       BIGINT;
  v_bidding_id   BIGINT;
BEGIN
  SELECT branch_id INTO v_branch_id FROM branch LIMIT 1;
  SELECT user_id INTO v_bank_uid FROM users WHERE email = 'live_auction_officer@loanverse.test' LIMIT 1;
  SELECT user_id INTO v_cust_uid FROM users WHERE email = 'live_bidder_customer@loanverse.test' LIMIT 1;
  SELECT collateral_id INTO v_coll_id FROM collateral WHERE status = 'eligible_for_auction' ORDER BY created_at DESC LIMIT 1;

  IF v_bank_uid IS NULL THEN
    RAISE EXCEPTION 'Bank user not found. Run the inserts for users first.';
  END IF;
  IF v_cust_uid IS NULL THEN
    RAISE EXCEPTION 'Customer user not found. Run the inserts for users first.';
  END IF;
  IF v_coll_id IS NULL THEN
    RAISE EXCEPTION 'No eligible collateral found. Run collateral insert.';
  END IF;

  INSERT INTO task (type, due_date, user_id, logs, status)
  VALUES ('auction_application', NOW() + INTERVAL '7 days', NULL, '{}', 'open')
  RETURNING task_id INTO v_task_id;

  INSERT INTO auction (
    collateral_id, min_bid_value, starting_time, ending_time, created_at, creator_user_id, status, winning_bid_id
  ) VALUES (
    v_coll_id,
    10000.00,
    NOW() - INTERVAL '1 hour',   -- started 1 hour ago
    NOW() + INTERVAL '24 hours', -- ends in 24 hours
    NOW(),
    v_bank_uid,
    'live',
    NULL
  )
  RETURNING auction_id INTO v_auction_id;

  INSERT INTO auction_application (
    user_id, auction_id, created_at, status,
    net_worth_certificate_document, identity_proof_document, terms_and_condition, task_id
  ) VALUES (
    v_cust_uid,
    v_auction_id,
    NOW(),
    'approved',
    'dummy-networth-doc',
    'dummy-identity-doc',
    true,
    v_task_id
  )
  RETURNING auction_application_id INTO v_app_id;

  UPDATE task SET logs = jsonb_build_object('auction_application_id', v_app_id) WHERE task_id = v_task_id;

  -- Optional: one initial bid so "current highest" is visible
  INSERT INTO bidding (user_id, auction_id, bid_amt, time_stamp)
  VALUES (v_cust_uid, v_auction_id, 15000.00, NOW())
  RETURNING bidding_id INTO v_bidding_id;

  UPDATE auction SET winning_bid_id = v_bidding_id WHERE auction_id = v_auction_id;

  RAISE NOTICE 'Live bidding dummy data created: auction_id = %, customer user_id = %', v_auction_id, v_cust_uid;
END $$;

-- =============================================
-- How to test
-- =============================================
-- 1. Log in as customer:  live_bidder_customer@loanverse.test  /  password
-- 2. Go to Customer Auctions (e.g. /cust/auctions).
-- 3. Under "My auctions" you should see the approved application and "Live bidding" link.
-- 4. Open "Live bidding" for that auction (or go to /cust/auctions/<auction_id>/live).
-- 5. Place a bid higher than 15000 (e.g. 20000).
--
-- To get the auction_id for the URL:
--   SELECT auction_id FROM auction WHERE status = 'live' ORDER BY created_at DESC LIMIT 1;
