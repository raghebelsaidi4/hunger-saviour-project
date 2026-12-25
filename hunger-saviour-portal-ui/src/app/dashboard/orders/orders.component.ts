import { HttpClient } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { AuthService } from 'src/app/services/auth.service';

interface OrderView {
  orderId: string;
  createdDate: string;
  orderStatus: string;
  totalPrice: number;
  items: { itemName: string; quantity: number }[];
}

@Component({
  selector: 'app-orders',
  template: `
    <div class="container my-4">
      <h4 class="fw-bold mb-3">My Orders</h4>

      <p *ngIf="loading">Loading...</p>
      <p *ngIf="failed" class="text-danger">Could not load your orders.</p>
      <p *ngIf="!loading && !failed && orders.length === 0">No orders yet.</p>

      <div class="card shadow-sm mb-3" *ngFor="let order of orders">
        <div class="card-body">
          <div class="d-flex justify-content-between fw-bold">
            <span>{{ order.createdDate | date: 'medium' }}</span>
            <span>Rs.{{ order.totalPrice | number: '1.2-2' }}</span>
          </div>
          <div class="text-secondary">{{ order.orderStatus }}</div>
          <ul class="mb-0 mt-2">
            <li *ngFor="let item of order.items">{{ item.itemName }} x {{ item.quantity }}</li>
          </ul>
        </div>
      </div>
    </div>
  `
})
export class OrdersComponent implements OnInit {
  orders: OrderView[] = [];
  loading = true;
  failed = false;

  constructor(private httpClient: HttpClient, private authService: AuthService) {}

  ngOnInit(): void {
    const username = encodeURIComponent(this.authService.getUsername() ?? '');

    this.httpClient
      .get<any[]>(`http://localhost:8765/orders/${username}`)
      .subscribe({
        next: data => {
          this.orders = data
            .map(order => ({ ...order, items: this.parseItems(order.orderJson) }))
            .sort((a, b) => b.createdDate.localeCompare(a.createdDate));
          this.loading = false;
        },
        error: () => {
          this.failed = true;
          this.loading = false;
        }
      });
  }

  // Old test orders may hold an empty or unexpected cart value
  private parseItems(orderJson: string): OrderView['items'] {
    try {
      const items = JSON.parse(orderJson);
      return Array.isArray(items) ? items : [];
    } catch {
      return [];
    }
  }
}
