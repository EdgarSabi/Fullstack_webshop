import {inject, Injectable,signal} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {environment} from '../../environments/environment';
import {Order} from '../models/order';


@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private httpClient = inject(HttpClient);
  private orders = signal<Order[]>([]);
  public ordersForProductName: Order[] = [];

  getOrders() {
    return this.orders.asReadonly()
  }

  createOrder(order: Order) {
    return this.orders.update(prevOrders => [...prevOrders, order]);
  }

  async updateOrder(order: Order): Promise<any> {
    try {
      // Prepare DTO to send, adjust date format and property names if needed
      const orderDTO = {
        orderId: order.orderId,
        totalPrice: order.totalPrice,
        date: new Date(order.date).toISOString().split('T')[0], // "YYYY-MM-DD"
        status: order.status,
        retour: order.retour,
        user_id: order.userId,
        orderItems: order.orderItems,
      };

      console.log('Order DTO to send:', orderDTO);

      const response = await fetch(`${environment.apiUrl}/orders/${order.orderId}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(orderDTO),
      });

      if (!response.ok) {
        throw new Error(`Server gaf status ${response.status}`);
      }

      return await response.json(); // successful update returns updated OrderDTO
    } catch (error) {
      console.error('Fout bij het updaten van order:', error);
      throw error;
    }
  }

  public loadOrdersByUserId(userId: number) {
    this.httpClient.get<Order[]>(`${environment.apiUrl}/orders?userId=${userId}`).subscribe({
          next: (orders) => {
            this.orders.set(orders);
            this.ordersForProductName = orders;},
          error: (error) => console.error('error loading orders', error)
        }
    )
  }
}