import { Component, inject } from "@angular/core";
import { Router, RouterLink } from "@angular/router";
import { CustomUserService } from "../services/customUser.service.";
import { LoginService } from "../services/login.service";
import { ProductService } from "../services/product.service";
import { FormsModule } from "@angular/forms";
import {
  TranslateDirective,
  TranslatePipe,
  TranslateService,
} from "@ngx-translate/core";
import { SwitchLanguageComponent } from "./switch-language/switch-language.component";
import translationsEN from "../../../public/i18n/en.json";
import translationsNL from "../../../public/i18n/nl.json";
import { CommonModule } from "@angular/common";

@Component({
  selector: "app-header",
  imports: [
    RouterLink,
    FormsModule,
    TranslatePipe,
    SwitchLanguageComponent,
    CommonModule,
  ],
  templateUrl: "./header.component.html",
  styleUrl: "./header.component.scss",
})
export class HeaderComponent {
  private customUserService = inject(CustomUserService);
  private loginService = inject(LoginService);
  protected userInfo = this.customUserService.getUserInfo();
  private router = inject(Router);

  onUserClick() {
    const user = this.userInfo(); // Access the Signal value directly
    if (user) {
      console.log("Navigating to:", `userProfile/${user.email}`);
      console.log("User Info:", user); // Check if user info is populated
      this.router.navigate([`userProfile/${user.email}`]);
    } else {
      console.log("User not logged in");
      this.router.navigate(["/login"]);
    }
  }

  get isAdmin(): boolean {
    const isAdmin = this.loginService.isAdmin()();
    // console.log("isAdmin:", isAdmin);
    return isAdmin;
  }

  get isLoggedIn(): boolean {
    const isLoggedIn = this.loginService.isLoggedIn()();
    return isLoggedIn;
  }

  isNavbarActive: boolean = false;

  toggleNavbar(): void {
    this.isNavbarActive = !this.isNavbarActive;
  }

  private translateService = inject(TranslateService);

  constructor() {
    this.initialiseTranslateService();
  }

  private initialiseTranslateService() {
    this.translateService.addLangs(["nl", "en"]);
    this.translateService.setTranslation("en", translationsEN);
    this.translateService.setTranslation("nl", translationsNL);
  }
}
