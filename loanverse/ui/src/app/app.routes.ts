import { Routes } from '@angular/router';
import { authGuard } from './guards/auth.guard';
import { roleGuard } from './guards/role.guard';
import { AuthLayoutComponent } from './layout/auth-layout/auth-layout.component';
import { MainLayoutComponent } from './layout/main-layout/main-layout.component';
import { LandingComponent } from './pages/landing/landing.component';
import { CustomerRegisterSendOtpComponent } from './pages/customer-register/customer-register-send-otp.component';
import { CustomerRegisterVerifyOtpComponent } from './pages/customer-register/customer-register-verify-otp.component';
import { SigninCustomerComponent } from './pages/signin-customer/signin-customer.component';
import { CustomerForgotPasswordComponent } from './pages/customer-forgot-password/customer-forgot-password.component';
import { BankSigninComponent } from './pages/bank-signin/bank-signin.component';
import { BankResetPasswordComponent } from './pages/bank-reset-password/bank-reset-password.component';
import { CustomerDashboardComponent } from './pages/dashboards/customer-dashboard/customer-dashboard.component';
import { BankDashboardComponent } from './pages/dashboards/bank-dashboard/bank-dashboard.component';
import { PlaceholderComponent } from './pages/placeholders/placeholder.component';
import { CustomerProfileComponent } from './pages/customer-profile/customer-profile.component';
import { UserRole } from './models';
import { AdminLayoutComponent } from './layout/admin-layout/admin-layout.component';
import { AdminDashboardComponent } from './pages/admin-dashboard/admin-dashboard.component';
import { NewLoanApplicationComponent } from './pages/loan-application-new/new-loan-application.component';
import { TasksPageComponent } from './pages/tasks-page/tasks-page.component';
import { TaskDetailComponent } from './pages/task-detail/task-detail.component';
import { LoanApplicationDetailComponent } from './pages/loan-application-detail/loan-application-detail.component';
import { LoanDetailComponent } from './pages/loan-detail/loan-detail.component';
import { CollateralPageComponent } from './pages/collateral-page/collateral-page.component';
import { BankLoansPageComponent } from './pages/bank-loans-page/bank-loans-page.component';
import { BankLoanDetailComponent } from './pages/bank-loan-detail/bank-loan-detail.component';
import { AuctionsPageComponent } from './pages/auctions-page/auctions-page.component';
import { CustomerAuctionsDashboardComponent } from './pages/customer-auctions-dashboard/customer-auctions-dashboard.component';
import { LiveBiddingPageComponent } from './pages/live-bidding-page/live-bidding-page.component';

const bankRoles: UserRole[] = ['admin', 'management', 'loan_officer', 'field_officer'];

export const routes: Routes = [
  {
    path: '',
    component: MainLayoutComponent,
    children: [{ path: '', component: LandingComponent }],
  },

  {
    path: 'cust/register',
    component: AuthLayoutComponent,
    children: [{ path: '', component: CustomerRegisterSendOtpComponent }],
  },
  {
    path: 'cust/register/verify',
    component: AuthLayoutComponent,
    children: [{ path: '', component: CustomerRegisterVerifyOtpComponent }],
  },
  {
    path: 'cust/signin',
    component: AuthLayoutComponent,
    children: [{ path: '', component: SigninCustomerComponent }],
  },
  {
    path: 'cust/forgot-password',
    component: AuthLayoutComponent,
    children: [{ path: '', component: CustomerForgotPasswordComponent }],
  },
  {
    path: 'bank/signin',
    component: AuthLayoutComponent,
    children: [{ path: '', component: BankSigninComponent }],
  },
  {
    path: 'bank/reset-password',
    component: AuthLayoutComponent,
    canActivate: [authGuard, roleGuard(bankRoles)],
    children: [{ path: '', component: BankResetPasswordComponent }],
  },

  {
    path: 'cust/dashboard',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(['customer'])],
    children: [{ path: '', component: CustomerDashboardComponent }],
  },
  {
    path: 'cust/profile',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(['customer'])],
    children: [{ path: '', component: CustomerProfileComponent }],
  },
  {
    path: 'cust/application/:id',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(['customer'])],
    children: [{ path: '', component: LoanApplicationDetailComponent }],
  },
  {
    path: 'cust/loan/:id',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(['customer'])],
    children: [{ path: '', component: LoanDetailComponent }],
  },
  {
    path: 'bank/dashboard',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(bankRoles)],
    children: [{ path: '', component: BankDashboardComponent }],
  },

  {
    path: 'cust/loans',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(['customer'])],
    children: [{ path: '', component: PlaceholderComponent }],
  },
  {
    path: 'cust/applications',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(['customer'])],
    children: [
      { path: '', component: PlaceholderComponent },
      { path: 'new', component: NewLoanApplicationComponent },
    ],
  },
  {
    path: 'cust/auctions',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(['customer'])],
    children: [
      { path: '', component: CustomerAuctionsDashboardComponent },
      { path: ':auctionId/live', component: LiveBiddingPageComponent },
    ],
  },
  {
    path: 'bank/tasks',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(bankRoles)],
    children: [{ path: '', component: TasksPageComponent }],
  },
  {
    path: 'bank/task/:id',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(bankRoles)],
    children: [{ path: '', component: TaskDetailComponent }],
  },
  {
    path: 'bank/loans',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(bankRoles)],
    children: [{ path: '', component: BankLoansPageComponent }],
  },
  {
    path: 'bank/loan/:id',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(bankRoles)],
    children: [{ path: '', component: BankLoanDetailComponent }],
  },
  {
    path: 'bank/collateral',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(bankRoles)],
    children: [{ path: '', component: CollateralPageComponent }],
  },
  {
    path: 'bank/auctions',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard(bankRoles)],
    children: [{ path: '', component: AuctionsPageComponent }],
  },

  {
    path: 'admin',
    component: AdminLayoutComponent,
    canActivate: [authGuard, roleGuard(['admin'])],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: AdminDashboardComponent },
    ],
  },

  { path: '**', redirectTo: '' },
];
