import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class RetourService {
    private apiUrl = 'http://localhost:8080/api/retours';

    constructor(private http: HttpClient) {}

    createRetour(data: {
        orderId: number;
        name: string;
        email: string;
        description: string;
        dateofRetour: string;
        dateofArrival: string;
    }): Observable<any> {
        return this.http.post(this.apiUrl, data);
    }
}