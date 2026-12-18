import { provideHttpClient } from '@angular/common/http';
import { bootstrapApplication } from '@angular/platform-browser';
import { BillingApp } from './billing-app';

bootstrapApplication(BillingApp, { providers: [provideHttpClient()] }).catch(console.error);
