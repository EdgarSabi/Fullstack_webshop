import { Injectable } from "@angular/core";
import { CanActivate, Router } from "@angular/router";
import { LoginService } from "../services/login.service";

@Injectable({
  providedIn: "root",
})
export class AdminAuthGuard implements CanActivate {
  constructor(private loginService: LoginService, private router: Router) {}

  canActivate(): boolean {
    const isAdmin = this.loginService.isAdmin();

    if (!this.loginService.isLoggedIn()) {
      this.router.navigate(["/login"]);
      return false;
    }

    if (!isAdmin) {
      this.router.navigate(["/login"]);
      return false;
    }

    return true;
  }

}
