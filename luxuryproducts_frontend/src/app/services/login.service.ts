import { inject, Injectable, signal } from "@angular/core";
import { Login } from "../models/login";
import { HttpClient } from "@angular/common/http";
import { Token } from "../models/token";
import { BehaviorSubject, tap } from "rxjs";
import { environment } from "../../environments/environment";

@Injectable({
  providedIn: "root",
})
export class LoginService {
  private httpClient = inject(HttpClient);
  private loggedIn: boolean = false;
  private token: string | null = null;
  private loginStatusSubject: BehaviorSubject<boolean> =
    new BehaviorSubject<boolean>(false);
  private isAdminSignal = signal<boolean>(false);

  constructor() {
    this.loadTokensFromLocalStorage();
    if (this.token != null) {
      this.loggedIn = true;
      this.isAdminSignal.set(this.checkAdmin(this.token));
      this.refreshTokenIfNeeded();
    }
  }

  private checkAdmin(token: string): boolean {
    try {
      const payload = JSON.parse(atob(token.split(".")[1]));
      console.log("Token payload:", payload);
      console.log("Role from token:", payload.role);
      return payload.role === "admin";
    } catch (e) {
      console.error(" Ongeldige token voor admin check:", e);
      return false;
    }
  }

  private loggedInSignal = signal<boolean>(false); // signal to track logged in state

  public isLoggedIn() {
    return this.loggedInSignal.asReadonly(); // make it read-only for the components
  }

  // public isLoggedIn() {
  //   return this.loggedIn;
  // }
  public getAuthToken() {
    return this.token;
  }

  public getRefreshToken(): string | null {
    return localStorage.getItem("refreshToken");
  }

  public logout() {
    this.loggedIn = false;
    this.token = null;
    this.removeTokensFromLocalStorage();
  }

  login(login: Login) {
    return this.httpClient
      .post<Token>(`${environment.apiUrl}/auth/login`, login)
      .pipe(
        tap((res) => {
          if (res.token && res.refreshToken) {
            this.loggedInSignal.set(true); // Update login state
            this.isAdminSignal.set(this.checkAdmin(res.token));
            this.token = res.token;
            this.saveTokensInLocalStorage(res.token, res.refreshToken);
          }
        })
      );
  }



  // constructor() {
  //   this.loadTokenFromLocalStorage();
  //   if (this.token != null) {
  //     this.loggedIn = true;
  //   }
  // }

  private loadTokenFromLocalStorage() {
    this.token = localStorage.getItem("authToken");
  }

  // public login(login: Login) {
  //   const subscription = this.httpClient
  //     .post<Token>(`${environment.apiUrl}/auth/login`, login)
  //     .pipe(
  //       tap((Token) => {
  //         if (Token.token) {
  //           this.loggedIn = true;
  //           this.saveTokenInLocalStorage(Token.token);
  //           this.token = Token.token;
  //         }
  //       })
  //     );
  //
  //   return subscription;
  // }

  public getLoggedInEmail(): string | null {
    const token = this.getAuthToken();
    if (!token) return null;

    try {
      const payload = JSON.parse(atob(token.split(".")[1]));
      return payload.email || null;
    } catch (e) {
      console.error("Invalid token", e);
      return null;
    }
  }

  // isAdmin(): boolean {
  //   const token = localStorage.getItem("authToken");
  //   if (!token) return false;

  //   try {
  //     const payload = JSON.parse(atob(token.split(".")[1]));
  //     return payload.role === "ROLE_ADMIN";
  //   } catch (e) {
  //     console.error("❌ Ongeldige token:", e);
  //     return false;
  //   }
  // }

  public isAdmin() {
  return this.isAdminSignal.asReadonly();
}

  private saveTokenInLocalStorage(token: string) {
    localStorage.setItem("authToken", token);
  }
  private removeTokenFromLocalStorage() {
    localStorage.removeItem("authToken");
  }

  public refreshAccessToken() {
    const refreshToken = this.getRefreshToken();
    if (!refreshToken) {
      throw new Error("Refresh token not available.");
    }

    return this.httpClient
      .post<Token>(`${environment.apiUrl}/auth/refresh-token`, {
        refreshToken: refreshToken,
      })
      .pipe(
        tap((res) => {
          if (res.token && res.refreshToken) {
            this.token = res.token;
            this.saveTokensInLocalStorage(res.token, res.refreshToken);
          }
        })
      );
  }

  private saveTokensInLocalStorage(token: string, refreshToken: string) {
    localStorage.setItem("authToken", token);
    localStorage.setItem("refreshToken", refreshToken);
  }

  private removeTokensFromLocalStorage() {
    localStorage.removeItem("authToken");
    localStorage.removeItem("refreshToken");
  }

  private loadTokensFromLocalStorage() {
    this.token = localStorage.getItem("authToken");
  }

  refreshTokenIfNeeded() {
    if (this.token) {
      const tokenData = this.decodeToken(this.token);
      const currentTime = Math.floor(Date.now() / 1000); // Get current time in seconds

      // If token is expired, refresh it
      if (tokenData.exp < currentTime) {
        this.refreshAccessToken().subscribe({
          next: (newToken) => {
            this.token = newToken.token; // Ensure the token is updated
            this.saveTokensInLocalStorage(
              newToken.token,
              newToken.refreshToken
            );
          },
          error: (err) => {
            console.error("Error refreshing token:", err);
          },
        });
      }
    }
  }

  decodeToken(token: string) {
    const payload = token.split(".")[1];
    return JSON.parse(atob(payload));
  }
}
