import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface OrderItemDTO {
    orderItemId: number;
    quantity: number;
    subtotal: number;
    retour: boolean;
    product_id: number;
    order_id: number;
}

@Injectable({
    providedIn: 'root'
})
export class OrderItemService {
    private apiUrl = 'http://localhost:8080/api/orderitems';

    constructor(private http: HttpClient) {}

    updateOrderItem(orderItemId: number, dto: OrderItemDTO): Observable<any> {
        return this.http.put(`${this.apiUrl}/${orderItemId}`, dto);
    }
}
