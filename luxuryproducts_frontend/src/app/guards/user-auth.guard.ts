import { Injectable } from "@angular/core";
import {
  CanActivate,
  ActivatedRouteSnapshot,
  Router,
  UrlTree,
} from "@angular/router";
import { LoginService } from "../services/login.service";

@Injectable({
  providedIn: "root",
})
export class UserAuthGuard implements CanActivate {
  constructor(private loginService: LoginService, private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot): boolean | UrlTree {
    if (!this.loginService.isLoggedIn()) {
      return this.router.parseUrl("/login");
    }

    const loggedInEmail = this.loginService.getLoggedInEmail();
    const routeEmail = route.paramMap.get("email");

    if (!loggedInEmail || !routeEmail || loggedInEmail !== routeEmail) {
      return this.router.parseUrl("/login");
    }

    return true;
  }
}
