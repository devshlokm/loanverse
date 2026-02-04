# Loanverse UI – Structure

## Folders

- **pages/** – Route-level page components (e.g. home, signin, dashboard). Use `app/pages/*` for lazy-loaded or direct routes.
- **models/** – TypeScript interfaces and types (e.g. `ApiResponse`, `UserRole`, `PageResponse`). Re-exported from `app/models/index.ts`.
- **services/** – Singleton services: `ApiService`, `AuthService`, `LoadingService`, `ErrorHandlerService`, `CaptchaService`. Re-exported from `app/services/index.ts`.
- **pipes/** – Standalone pipes (e.g. `SafeHtmlPipe`). Re-exported from `app/pipes/index.ts`.
- **components/** – Reusable UI (e.g. `GlobalSpinnerComponent`). Use in layouts or pages.

## Config

- **environments/** – `environment.ts` (production), `environment.development.ts` (dev). `apiUrl` is `http://localhost:5001` in dev.
- **interceptors/** – `authTokenInterceptor`, `loadingInterceptor`, `errorInterceptor` (registered in `app.config.ts`).
- **guards/** – `authGuard`, `roleGuard(allowedRoles)` for role-based routes.

## Bootstrap

- **Bootstrap 5** CSS is included in `angular.json`.
- **ng-bootstrap** components are used as needed (e.g. `NgbAlertModule` on the home page). Import other modules (e.g. `NgbModalModule`, `NgbDropdownModule`) in the components that use them.

## Run

- `npm start` – dev server at http://localhost:4200 (backend at 5001).
- `npm run build` – production build.
