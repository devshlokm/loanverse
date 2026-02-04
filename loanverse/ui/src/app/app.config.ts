import { ApplicationConfig, provideZoneChangeDetection, importProvidersFrom } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideAnimations } from '@angular/platform-browser/animations';

import {
  LucideAngularModule,
  Landmark,
  LogIn,
  Building2,
  UserPlus,
  LogOut,
  Sun,
  Moon,
  RefreshCw,
  ArrowLeft,
  CircleCheck,
  FileCheck,
  BarChart3,
  Gavel,
  Wallet,
  FileText,
  ListChecks,
  ClipboardList,
  Search,
  Plus,
  Pencil,
  Archive,
  Settings,
  UserCircle,
  Bell,
  X,
  ChevronRight,
  FileEdit,
  Car,
  House,
} from 'lucide-angular';

import { routes } from './app.routes';
import { authTokenInterceptor } from './interceptors/auth-token.interceptor';
import { loadingInterceptor } from './interceptors/loading.interceptor';
import { errorInterceptor } from './interceptors/error.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),
    provideHttpClient(
      withInterceptors([authTokenInterceptor, loadingInterceptor, errorInterceptor])
    ),
    provideAnimations(),
    importProvidersFrom(
      LucideAngularModule.pick({
        Landmark,
        LogIn,
        Building2,
        UserPlus,
        LogOut,
        Sun,
        Moon,
        RefreshCw,
        ArrowLeft,
        CircleCheck,
        FileCheck,
        BarChart3,
        Gavel,
        Wallet,
        FileText,
        ListChecks,
        ClipboardList,
        Search,
        Plus,
        Pencil,
        Archive,
        Settings,
        UserCircle,
        Bell,
        X,
        ChevronRight,
        FileEdit,
        Car,
        House,
      })
    ),
  ],
};
