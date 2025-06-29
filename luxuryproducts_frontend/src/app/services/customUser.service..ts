import { inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { User } from '../models/customUser';
import { environment } from '../../environments/environment';
import { catchError, tap, throwError } from 'rxjs';

@Injectable({
    providedIn: 'root',
})
export class CustomUserService {
    private user = signal<User | null>(null);
    private httpClient = inject(HttpClient);

    constructor() {
        // Load from localStorage on app init
        const storedUser = localStorage.getItem('user');
        if (storedUser) {
            this.user.set(JSON.parse(storedUser));
        }
    }

    getUserInfo() {
        return this.user.asReadonly();
    }

    setUserInfo(user: User) {
        this.user.set(user);
        localStorage.setItem('user', JSON.stringify(user)); // save to localStorage
    }

    clearUserInfo() {
        this.user.set(null);
        localStorage.removeItem('user'); // remove from localStorage
    }

    public loadUserByEmail(email: string) {
        return this.httpClient.get<User>(`${environment.apiUrl}/users/${email}`).pipe(
            tap((userData) => {
                this.user.set(userData);
                localStorage.setItem('user', JSON.stringify(userData)); // persist
            }),
            catchError((error) => {
                console.error('Failed to load user:', error);
                return throwError(() => new Error('Failed to load user.'));
            })
        );
    }
}
