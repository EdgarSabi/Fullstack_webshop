import { Injectable } from "@angular/core";
import { HttpClient, HttpParams } from "@angular/common/http";
import { Observable } from "rxjs";
import { Giftcard } from "../models/giftcard";
import { GiftcardRedemptionRequest } from "../models/giftcardRedemption";
import { GiftcardResponse } from "../models/giftcardResponse";
import { environment } from "../../environments/environment";

@Injectable({
  providedIn: "root",
})
export class GiftcardService {
  private readonly apiUrl = environment.apiUrl;
  private readonly giftCardUrl = `${this.apiUrl}/giftcards`;

  constructor(private http: HttpClient) {}

  getAllGiftcards(): Observable<Giftcard[]> {
    return this.http.get<Giftcard[]>(this.giftCardUrl);
  }

  redeemGiftcard(
    redemptionRequest: GiftcardRedemptionRequest
  ): Observable<GiftcardResponse> {
    return this.http.post<GiftcardResponse>(
      `${this.giftCardUrl}/redeem`,
      redemptionRequest
    );
  }

updateGiftcardBalance(code: string, amountUsed: number): Observable<Giftcard> {
  const payload = {
    code,
    amountUsed,
  };
  return this.http.post<Giftcard>(`${this.giftCardUrl}/update-balance`, payload);
}


  executeGiftcardRedemption(code: string) {
    return this.http.post(`${environment.apiUrl}/giftcards/redeem`, {
      code: code,
    });
  }

  validateGiftcard(code: string): Observable<boolean> {
    const params = new HttpParams().set("code", code);
    return this.http.get<boolean>(`${this.giftCardUrl}/validate`, { params });
  }

  getGiftcardBalance(code: string): Observable<number> {
    return this.http.get<number>(`${this.giftCardUrl}/balance/${code}`);
  }

  getPurchasedGiftcards(ownerId: number): Observable<Giftcard[]> {
    return this.http.get<Giftcard[]>(`${this.giftCardUrl}/purchased`, {
      params: new HttpParams().set("ownerId", ownerId.toString()),
    });
  }

  getGiftcardsInUse(userId: number): Observable<Giftcard[]> {
    return this.http.get<Giftcard[]>(`${this.giftCardUrl}/using`, {
      params: new HttpParams().set("userId", userId.toString()),
    });
  }

  getAllUserGiftcards(
    userId: number
  ): Observable<{ purchased: Giftcard[]; using: Giftcard[] }> {
    return this.http.get<{ purchased: Giftcard[]; using: Giftcard[] }>(
      `${this.giftCardUrl}/all`,
      {
        params: new HttpParams().set("userId", userId.toString()),
      }
    );
  }

}
