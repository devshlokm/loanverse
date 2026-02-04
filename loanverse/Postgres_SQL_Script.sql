-- ENUM Types
CREATE TYPE user_role AS ENUM (
    'customer', 'admin', 'management', 'loan_officer', 'field_officer'
);

CREATE TYPE collateral_status AS ENUM (
    'under_review', 'active', 'eligible_for_auction', 'released'
);

CREATE TYPE collateral_type AS ENUM (
    'property', 'jewellery', 'securities', 'auto'
);

CREATE TYPE jewellery_type AS ENUM ('gold', 'silver');

CREATE TYPE securities_type AS ENUM ('share', 'bond', 'mf');

CREATE TYPE auto_type AS ENUM ('wheeler_4', 'wheeler_2');

CREATE TYPE loan_application_status AS ENUM (
    'incomplete', 'under_review_loan_officer', 
    'under_review_branch_manager', 'rejected', 'kfs_ready', 'disbursed'
);

CREATE TYPE task_type AS ENUM ('loan_application', 'auction_application', 'field_task');

CREATE TYPE auction_status AS ENUM ('scheduled', 'canceled', 'live', 'completed');

CREATE TYPE transaction_type AS ENUM ('debit', 'credit');

CREATE TYPE employment_type AS ENUM ('salaried', 'self_employed');

CREATE TYPE loan_type AS ENUM (
    'personal_loan_no_collateral', 'home_loan', 'auto_loan', 
    'personal_loan_property', 'personal_loan_jewellery', 'personal_loan_securities'
);

CREATE TYPE notification_type AS ENUM ('loan', 'loan_application', 'auction');

CREATE TYPE auction_application_status_type AS ENUM (
    'incomplete', 'under_review', 'approved', 'rejected'
);

CREATE TYPE loan_status_type AS ENUM (
    'month_delay_1', 'month_delay_2', 'npa', 'closed', 'normal'
);

-- =============================================
-- Core Tables
-- =============================================

-- Users master: includes credentials and role
CREATE TABLE users (
    user_id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    middle_name VARCHAR(100),
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(320) NOT NULL UNIQUE,
    phone CHAR(10) NOT NULL UNIQUE,
    password_hashed VARCHAR(255) NOT NULL,
    role user_role NOT NULL,
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    reset_password BOOLEAN DEFAULT FALSE,
    status BOOLEAN DEFAULT TRUE,
    CONSTRAINT chk_phone_digits CHECK (phone ~ '^[0-9]{10}$')
);

-- Audit logs: basic user activity tracking
CREATE TABLE logs (
    log_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    action TEXT,
    time_stamp TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);

-- Address master: reusable address entries
CREATE TABLE address (
    address_id BIGSERIAL PRIMARY KEY,
    address_line_1 VARCHAR(255) NOT NULL,
    address_line_2 VARCHAR(255),
    pincode CHAR(6) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    CONSTRAINT chk_pincode_digits CHECK (pincode ~ '^[0-9]{6}$')
);

-- Customer profile: KYC & identifiers, linked to users
CREATE TABLE customer_profile (
    user_id BIGINT PRIMARY KEY REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    date_of_birth DATE NOT NULL,
    pan CHAR(10) NOT NULL UNIQUE,
    aadhar CHAR(12) NOT NULL UNIQUE,
    address_id BIGINT REFERENCES address(address_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    updated_at TIMESTAMPTZ,
    CONSTRAINT chk_pan_format CHECK (pan ~ '^[A-Z]{5}[0-9]{4}[A-Z]{1}$'),
    CONSTRAINT chk_aadhar_digits CHECK (aadhar ~ '^[0-9]{12}$')
);

-- Branches: banking branches with service coverage (city/state for pincode lookup)
CREATE TABLE branch (
    branch_id BIGSERIAL PRIMARY KEY,
    branch_name VARCHAR(200) NOT NULL,
    branch_address TEXT NOT NULL,
    city VARCHAR(100),
    state VARCHAR(100),
    serviceable_pincodes JSONB NOT NULL
);

-- Loans master: tracks limits, outstanding, and status
CREATE TABLE loans (
    loan_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    current_interest_rate DOUBLE PRECISION NOT NULL,
    total_outstanding DECIMAL(19, 2) NOT NULL,
    total_limit DECIMAL(19, 2) NOT NULL,
    status loan_status_type NOT NULL,
    branch_id BIGINT REFERENCES branch(branch_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    ltv_ratio DOUBLE PRECISION
);

-- Collateral master: assets pledged against loans
CREATE TABLE collateral (
    collateral_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    status collateral_status NOT NULL,
    collateral_type collateral_type NOT NULL,
    valuation DECIMAL(19, 2) NOT NULL,
    updated_last TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    branch_id BIGINT REFERENCES branch(branch_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    valuation_document TEXT,
    noc_document TEXT,
    loan_id BIGINT REFERENCES loans(loan_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    rate DOUBLE PRECISION,
    unit VARCHAR(50)
);


-- Property collateral subtype
CREATE TABLE property (
    collateral_id BIGINT PRIMARY KEY REFERENCES collateral(collateral_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    address_id BIGINT REFERENCES address(address_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    area DOUBLE PRECISION NOT NULL,
    legal_clearance BOOLEAN NOT NULL,
    property_documents TEXT NOT NULL
);

-- Jewellery collateral subtype
CREATE TABLE jewellery (
    collateral_id BIGINT PRIMARY KEY REFERENCES collateral(collateral_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    type jewellery_type NOT NULL,
    weight DOUBLE PRECISION NOT NULL,
    purity DOUBLE PRECISION NOT NULL,
    documents TEXT NOT NULL
);

-- Securities collateral subtype
CREATE TABLE securities (
    collateral_id BIGINT PRIMARY KEY REFERENCES collateral(collateral_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    type securities_type NOT NULL,
    isin VARCHAR(12) NOT NULL,
    quantity DOUBLE PRECISION NOT NULL,
    demat_account_number VARCHAR(20) NOT NULL,
    ownership_documents TEXT NOT NULL,
    CONSTRAINT chk_isin_format CHECK (isin ~ '^[A-Z0-9]{12}$')
);

-- Auto collateral subtype
CREATE TABLE auto (
    collateral_id BIGINT PRIMARY KEY REFERENCES collateral(collateral_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    type auto_type NOT NULL,
    make VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    purchase_year SMALLINT NOT NULL,
    ownership_document TEXT NOT NULL
);

-- Loan application master: workflow state
CREATE TABLE loan_application (
    loan_application_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ,
    state JSONB,
    status loan_application_status NOT NULL
);

-- Task table: supports multiple domains
CREATE TABLE task (
    task_id BIGSERIAL PRIMARY KEY,
    type task_type NOT NULL,
    due_date TIMESTAMPTZ NOT NULL,
    user_id BIGINT REFERENCES users(user_id) ON DELETE SET NULL ON UPDATE CASCADE,
    logs JSONB,
    status VARCHAR(50) NOT NULL
);

-- Loan application detail: expanded info
CREATE TABLE loan_application_detail (
    loan_application_id BIGINT PRIMARY KEY REFERENCES loan_application(loan_application_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    loan_type loan_type NOT NULL,
    task_id BIGINT UNIQUE REFERENCES task(task_id) ON DELETE SET NULL ON UPDATE CASCADE,
    reject_reason TEXT,
    branch_id BIGINT REFERENCES branch(branch_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    field_check_list JSONB,
    loan_officer_check_list JSONB,
    loan_id BIGINT REFERENCES loans(loan_id) ON DELETE SET NULL ON UPDATE CASCADE,
    address_proof TEXT,
    id_proof TEXT,
    terms_and_condition BOOLEAN NOT NULL,
    loan_amount DECIMAL(19, 2) NOT NULL,
    loan_tenure INT NOT NULL,
    collateral_id BIGINT REFERENCES collateral(collateral_id) ON DELETE SET NULL ON UPDATE CASCADE,
    moratorium_months INT
);

-- Income details: underwriting info
CREATE TABLE income_details (
    loan_application_id BIGINT PRIMARY KEY REFERENCES loan_application(loan_application_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    salaried_or_self_employed employment_type NOT NULL,
    company_name VARCHAR(200) NOT NULL,
    gross_annual_income DECIMAL(19, 2) NOT NULL,
    address_id BIGINT REFERENCES address(address_id) ON DELETE SET NULL ON UPDATE CASCADE,
    designation VARCHAR(150) NOT NULL,
    gst_number CHAR(15),
    account_no VARCHAR(20) NOT NULL,
    ifsc CHAR(11),
    itr_proof TEXT,
    pay_slip TEXT,
    bank_statement TEXT,
    CONSTRAINT chk_ifsc_format CHECK (ifsc IS NULL OR ifsc ~ '^[A-Z]{4}0[A-Z0-9]{6}$'),
    CONSTRAINT chk_gstin_format CHECK (gst_number IS NULL OR gst_number ~ '^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z]{1}[1-9A-Z]{1}Z[0-9A-Z]{1}$'),
    CONSTRAINT chk_account_digits CHECK (account_no ~ '^[0-9]{9,20}$')
);



-- Bank employee details: associates users to branches
CREATE TABLE bank_employee (
    user_id BIGINT PRIMARY KEY REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    branch_id BIGINT REFERENCES branch(branch_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    emp_designation VARCHAR(150) NOT NULL
);

-- Field tasks: field officer reports
CREATE TABLE field_task (
    task_id BIGINT PRIMARY KEY REFERENCES task(task_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    loan_application_id BIGINT NOT NULL REFERENCES loan_application(loan_application_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    visit_date DATE NOT NULL,
    document_path TEXT NOT NULL
);

-- Notification system
CREATE TABLE notification (
    notification_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    type notification_type NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    time_stamp TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    message_title VARCHAR(200) NOT NULL,
    message_body TEXT NOT NULL,
    trigger_event VARCHAR(100) NOT NULL
);

-- Key Fact Statement (KFS)
CREATE TABLE kfs (
    loan_application_id BIGINT PRIMARY KEY REFERENCES loan_application(loan_application_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    loan_amount DECIMAL(19, 2) NOT NULL,
    loan_tenure INT NOT NULL,
    loan_interest_rate DOUBLE PRECISION NOT NULL,
    repayment_schedule JSONB NOT NULL,
    monthly_emi DECIMAL(19, 2) NOT NULL
);

-- Transactions: credits/debits related to loan account
CREATE TABLE transactions (
    transaction_id BIGSERIAL PRIMARY KEY,
    loan_id BIGINT NOT NULL REFERENCES loans(loan_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    amount DECIMAL(19, 2) NOT NULL,
    type transaction_type NOT NULL,
    description TEXT,
    time_stamp TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Auction master: schedules for collateral liquidation
CREATE TABLE auction (
    auction_id BIGSERIAL PRIMARY KEY,
    collateral_id BIGINT NOT NULL REFERENCES collateral(collateral_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    min_bid_value DECIMAL(19, 2) NOT NULL,
    starting_time TIMESTAMPTZ NOT NULL,
    ending_time TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    creator_user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    status auction_status NOT NULL,
    winning_bid_id BIGINT,
    CONSTRAINT chk_ending_after_start CHECK (ending_time > starting_time)
);

-- Auction applications: user bid requests
CREATE TABLE auction_application (
    auction_application_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    auction_id BIGINT NOT NULL REFERENCES auction(auction_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status auction_application_status_type NOT NULL,
    net_worth_certificate_document TEXT NOT NULL,
    identity_proof_document TEXT NOT NULL,
    terms_and_condition BOOLEAN NOT NULL,
    task_id BIGINT REFERENCES task(task_id) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- Bidding: actual bids placed
CREATE TABLE bidding (
    bidding_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(user_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    auction_id BIGINT NOT NULL REFERENCES auction(auction_id) ON DELETE RESTRICT ON UPDATE CASCADE,
    bid_amt DECIMAL(19, 2) NOT NULL,
    time_stamp TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Auction current highest bid (used during live auction; becomes winner when completed)
ALTER TABLE auction
    ADD CONSTRAINT fk_auction_winning_bid
    FOREIGN KEY (winning_bid_id) REFERENCES bidding(bidding_id) ON DELETE SET NULL ON UPDATE CASCADE;

-- =============================================
-- Branch table: add city/state if missing (for existing DBs)
-- =============================================
-- Run if branch was created without city/state:
-- ALTER TABLE branch ADD COLUMN IF NOT EXISTS city VARCHAR(100);
-- ALTER TABLE branch ADD COLUMN IF NOT EXISTS state VARCHAR(100);

-- =============================================
-- Sample branches: Tier 1, 2, 3 cities of India (serviceable_pincodes as JSONB array of strings)
-- =============================================
INSERT INTO branch (branch_name, branch_address, city, state, serviceable_pincodes) VALUES
-- Tier 1
('Loanverse Mumbai Fort', 'Fort House, 221 Dr D N Road, Fort', 'Mumbai', 'Maharashtra', '["400001","400002","400003","400004","400005"]'),
('Loanverse Mumbai Andheri', 'Andheri West, S V Road, Andheri', 'Mumbai', 'Maharashtra', '["400058","400059","400060","400061"]'),
('Loanverse Delhi Connaught Place', 'Block A, Connaught Place, New Delhi', 'New Delhi', 'Delhi', '["110001","110002","110003"]'),
('Loanverse Delhi Karol Bagh', 'Padam Singh Road, Karol Bagh', 'New Delhi', 'Delhi', '["110005","110006"]'),
('Loanverse Bangalore MG Road', 'MG Road, Bangalore', 'Bengaluru', 'Karnataka', '["560001","560002","560003"]'),
('Loanverse Bangalore Koramangala', '80 Feet Road, Koramangala', 'Bengaluru', 'Karnataka', '["560034","560035","560095"]'),
('Loanverse Chennai Anna Nagar', 'Anna Nagar East, Chennai', 'Chennai', 'Tamil Nadu', '["600102","600103","600040"]'),
('Loanverse Chennai T Nagar', 'Pondy Bazaar, T Nagar', 'Chennai', 'Tamil Nadu', '["600017","600018"]'),
('Loanverse Hyderabad Banjara Hills', 'Road No 12, Banjara Hills', 'Hyderabad', 'Telangana', '["500034","500082","500084"]'),
('Loanverse Hyderabad Secunderabad', 'MG Road, Secunderabad', 'Hyderabad', 'Telangana', '["500003","500025"]'),
('Loanverse Kolkata Park Street', 'Park Street, Kolkata', 'Kolkata', 'West Bengal', '["700016","700017","700071"]'),
('Loanverse Pune FC Road', 'Fergusson College Road, Pune', 'Pune', 'Maharashtra', '["411004","411005","411016"]'),
-- Tier 2
('Loanverse Ahmedabad SG Highway', 'SG Highway, Bodakdev', 'Ahmedabad', 'Gujarat', '["380054","380055","380058"]'),
('Loanverse Jaipur MI Road', 'MI Road, Jaipur', 'Jaipur', 'Rajasthan', '["302001","302002","302003"]'),
('Loanverse Lucknow Hazratganj', 'Hazratganj, Lucknow', 'Lucknow', 'Uttar Pradesh', '["226001","226002","226003"]'),
('Loanverse Chandigarh Sector 17', 'Sector 17, Chandigarh', 'Chandigarh', 'Chandigarh', '["160017","160018","160019"]'),
('Loanverse Coimbatore RS Puram', 'RS Puram, Coimbatore', 'Coimbatore', 'Tamil Nadu', '["641002","641003","641004"]'),
('Loanverse Kochi MG Road', 'MG Road, Ernakulam', 'Kochi', 'Kerala', '["682011","682016","682018"]'),
('Loanverse Indore Vijay Nagar', 'Vijay Nagar, Indore', 'Indore', 'Madhya Pradesh', '["452010","452011","452012"]'),
('Loanverse Nagpur Sitabuldi', 'Sitabuldi, Nagpur', 'Nagpur', 'Maharashtra', '["440012","440013","440018"]'),
-- Tier 3
('Loanverse Thrissur East Fort', 'East Fort, Thrissur', 'Thrissur', 'Kerala', '["680001","680003","680005"]'),
('Loanverse Tiruchirappalli Tennur', 'Tennur, Tiruchirappalli', 'Tiruchirappalli', 'Tamil Nadu', '["620017","620018","620021"]'),
('Loanverse Mysore KR Circle', 'KR Circle, Mysore', 'Mysuru', 'Karnataka', '["570001","570004","570005"]'),
('Loanverse Bhopal MP Nagar', 'MP Nagar, Bhopal', 'Bhopal', 'Madhya Pradesh', '["462011","462016","462021"]'),
('Loanverse Ludhiana Model Town', 'Model Town, Ludhiana', 'Ludhiana', 'Punjab', '["141002","141003","141008"]');

