import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';

interface Customer { id: number; name: string; email: string; }
interface Product { id: number; name: string; price: number; }
interface Item { productId: number | null; quantity: number; }
interface Invoice {
  id: number;
  issuedAt: string;
  customerName: string;
  currency: string;
  total: number;
  items: { productId: number; productName: string; quantity: number; unitPrice: number; total: number }[];
}

@Component({
  selector: 'app-billing',
  imports: [FormsModule, DatePipe, DecimalPipe],
  templateUrl: './billing.html',
})
export class BillingApp implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly gateway = 'http://localhost:9998';
  protected readonly customers = signal<Customer[]>([]);
  protected readonly products = signal<Product[]>([]);
  protected readonly invoices = signal<Invoice[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal('');
  protected readonly notice = signal('');
  protected customerId: number | null = null;
  protected items: Item[] = [{ productId: null, quantity: 1 }];

  ngOnInit() {
    void this.refresh();
  }

  protected async refresh() {
    await this.run(async () => {
      const [customers, products, invoices] = await Promise.all([
        firstValueFrom(this.http.get<{ _embedded?: { customers: Customer[] } }>(this.gateway + '/customers')),
        firstValueFrom(this.http.get<{ _embedded?: { products: Product[] } }>(this.gateway + '/products')),
        firstValueFrom(this.http.get<Invoice[]>(this.gateway + '/invoices')),
      ]);
      this.customers.set(customers._embedded?.customers ?? []);
      this.products.set(products._embedded?.products ?? []);
      this.invoices.set(invoices);
    });
  }

  protected async create() {
    if (!this.customerId || this.items.some(item => !item.productId || !Number.isInteger(item.quantity)
        || item.quantity < 1 || item.quantity > 1000)) {
      this.error.set('Sélectionnez un client, un produit et une quantité entière par ligne.');
      return;
    }
    await this.run(async () => {
      const invoice = await firstValueFrom(this.http.post<Invoice>(this.gateway + '/invoices', {
        customerId: this.customerId,
        items: this.items,
      }));
      this.invoices.update(invoices => [invoice, ...invoices]);
      this.customerId = null;
      this.items = [{ productId: null, quantity: 1 }];
      this.notice.set(`Facture n°${invoice.id} créée.`);
    });
  }

  private async run(action: () => Promise<void>) {
    if (this.loading()) return;
    this.loading.set(true);
    this.error.set('');
    this.notice.set('');
    try {
      await action();
    } catch {
      this.error.set('Impossible de terminer la requête. Vérifiez la disponibilité des services et réessayez.');
    } finally {
      this.loading.set(false);
    }
  }
}
