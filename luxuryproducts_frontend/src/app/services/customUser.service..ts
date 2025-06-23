import {inject, Injectable, signal} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {User} from '../models/customUser';
import {environment} from '../../environments/environment';
import {catchError, tap, throwError} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class CustomUserService {
  private user = signal<User | null> (null)
  private httpClient = inject(HttpClient);

  getUserInfo() {
    return this.user.asReadonly();
  }

    setUserInfo(user: User) {
        this.user.set(user);  // Update the user signal with new user data
    }

    public loadUserByEmail(email: string) {
        return this.httpClient.get<User>(`${environment.apiUrl}/users/${email}`).pipe(
            tap((userData) => this.user.set(userData)),  // Set user data after fetching
            catchError((error) => {
                console.error('Failed to load user:', error);
                return throwError(() => new Error('Failed to load user.'));
            })
        );
    }
}
