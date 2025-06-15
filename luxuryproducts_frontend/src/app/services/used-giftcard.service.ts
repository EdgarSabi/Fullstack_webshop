import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { HttpClient } from '@angular/common/http';
import { UsedGiftcard } from '../models/used-giftcard';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class UsedGiftcardService {
  private apiUrl = environment.apiUrl; 
  private readonly usedGiftcardUrl = `${this.apiUrl}/used-giftcards`;


  constructor(private http: HttpClient) {}

  getUsedGiftcardsByOrderId(orderId: number): Observable<UsedGiftcard[]> {
    return this.http.get<UsedGiftcard[]>(`${this.apiUrl}/order/${orderId}`);
  }

  getUsedGiftcardsByGiftcardId(giftcardId: number): Observable<UsedGiftcard[]> {
    return this.http.get<UsedGiftcard[]>(`${this.apiUrl}/giftcard/${giftcardId}`);
  }
}
