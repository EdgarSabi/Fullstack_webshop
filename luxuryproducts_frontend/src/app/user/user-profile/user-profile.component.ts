import {
  Component,
  DestroyRef,
  effect,
  inject,
  OnInit,
  signal,
} from "@angular/core";
import { CustomUserService } from "../../services/customUser.service.";
import { ActivatedRoute, Router } from "@angular/router";
import { OrderService } from "../../services/order.service";
import { LoginService } from "../../services/login.service";
import { GiftcardService } from "../../services/giftcard.service";
import { Giftcard } from "../../models/giftcard";
import { FormsModule } from "@angular/forms";
import { CommonModule } from "@angular/common";
import { TranslatePipe } from "@ngx-translate/core";

@Component({
  selector: "app-user-profile",
  imports: [FormsModule, CommonModule, TranslatePipe],
  templateUrl: "./user-profile.component.html",
  styleUrl: "./user-profile.component.scss",
})
export class UserProfileComponent implements OnInit {
  private customUserService = inject(CustomUserService);
  private orderService = inject(OrderService);
  private loginService = inject(LoginService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);
  private loggedInUser = this.loginService.getAuthToken();
  error = signal("");
  private giftcardService = inject(GiftcardService);
  protected purchasedGiftcards = signal<Giftcard[]>([]);
  protected usedGiftcards = signal<Giftcard[]>([]);
  protected activeTab: "purchased" | "used" = "purchased";

  protected switchTab(tab: "purchased" | "used"): void {
    this.activeTab = tab;
  }

  protected userInfo = this.customUserService.getUserInfo();
  protected usersOrders = this.orderService.getOrders();

  userIsAdmin: boolean = false;

  constructor() {
    effect(() => {
      const user = this.userInfo();
      if (!user && this.error()) {
        this.router.navigate(["/login"]);
      }
    });
  }

  trackByGiftcardCode(index: number, item: any) {
    return item.giftcardCode;
  }

  ngOnInit() {
    this.route.paramMap.subscribe((params) => {
      const email = params.get("email");

      if (email) {
        const subscription = this.customUserService
          .loadUserByEmail(email)
          .subscribe({
            error: (error: Error) => {
              this.error.set(error.message);
            },
            complete: () => {
              const user = this.userInfo();
              const userId = user?.userId;
              const userType = user?.userType;
              if (userId !== undefined) {
                this.loadOrdersByUserId(userId);
                this.loadGiftcards(userId);
              }
              if (userType !== undefined) {
                this.checkIfUserIsAdmin(userType);
              }
            },
          });
        this.destroyRef.onDestroy(() => {
          subscription.unsubscribe();
        });
      }
    });

    this.checkIfUserIsAdmin2();
  }

  loadOrdersByUserId(userId: number) {
    this.orderService.loadOrdersByUserId(userId);
  }

  loadGiftcards(userId: number): void {
    this.giftcardService.getAllUserGiftcards(userId).subscribe({
      next: (response) => {
        this.purchasedGiftcards.set(response.purchased);
        this.usedGiftcards.set(response.using);
      },
      error: (error) => {
        console.error("Error loading giftcards:", error);
        this.error.set("Failed to load giftcards");
      },
    });
  }

  trackByOrderItemId(_: number, item: any) {
    return item.orderItemId;
  }

  formatExpiryDate(date: string): string {
    return new Date(date).toLocaleDateString();
  }

  formatOrderDate(date: string): string {
    const options: Intl.DateTimeFormatOptions = {
      day: "2-digit",
      month: "2-digit",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
      hour12: false,
    };
    return new Date(date).toLocaleString("nl-NL", options);
  }

  onLogout() {
    this.loginService.logout();
    this.router.navigate([`/login`]);
  }

  checkIfUserIsAdmin(userType: string) {
    console.log(userType);
    if (userType === "admin") {
      this.userIsAdmin = true;
    } else {
      this.userIsAdmin = false;
    }
  }

  checkIfUserIsAdmin2() {
    const user = this.userInfo();
    const userType = user?.userType;

    if (userType === "admin") {
      this.userIsAdmin = true;
    } else {
      this.userIsAdmin = false;
    }
  }

  navigateToAdminpanel() {
    this.router.navigate(["/adminpanel"]);
  }

  getUniqueGiftcards(giftcards: any[]): any[] {
    if (!giftcards || giftcards.length === 0) {
      return [];
    }

    const uniqueGiftcards = new Map();

    giftcards.forEach(gc => {
      if (!uniqueGiftcards.has(gc.giftcardCode)) {
        uniqueGiftcards.set(gc.giftcardCode, gc);
      }
    });

    return Array.from(uniqueGiftcards.values());
  }
}
