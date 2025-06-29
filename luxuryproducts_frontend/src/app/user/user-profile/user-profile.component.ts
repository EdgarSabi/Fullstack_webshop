import {
  Component,
  DestroyRef,
  effect,
  inject,
  OnInit,
  signal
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
import { ProductService } from "../../services/product.service";
import { Product } from "../../models/product";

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
  private productService = inject(ProductService);
  private giftcardService = inject(GiftcardService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);

  protected usersOrders = this.orderService.getOrders(); // signal<Order[]>
  protected userInfo = this.customUserService.getUserInfo(); // signal<User>

  protected error = signal("");
  protected purchasedGiftcards = signal<Giftcard[]>([]);
  protected usedGiftcards = signal<Giftcard[]>([]);

  protected productNameMap = new Map<number, string>();

  protected activeTab: "purchased" | "used" = "purchased";
  protected userIsAdmin = false;

  constructor() {
    effect(() => {
      const user = this.userInfo();
      if (!user && this.error()) {
        this.router.navigate(["/login"]);
      }
    });

    effect(() => {
      const orders = this.usersOrders();
      const productIds = new Set<number>();

      orders.forEach((order) =>
          order.orderItems.forEach((item) => {
            if (!this.productNameMap.has(item.productId)) {
              productIds.add(item.productId);
            }
          })
      );

      productIds.forEach((id) => {
        this.productService.getProductById(id).subscribe({
          next: (product: Product) => {
            if (product) {
              this.productNameMap.set(id, product.name);
            }
          },
          error: () => {
            this.productNameMap.set(id, "Unknown product");
          },
        });
      });
    });
  }
  trackByGiftcardCode(index: number, item: any) {
    return item.giftcardCode;
  }

  ngOnInit() {
    const user = this.userInfo();
    if (user?.userId) {
      this.loadOrdersByUserId(user.userId);
      this.loadGiftcards(user.userId);
      this.checkIfUserIsAdmin(user.userType);
    }

    this.route.paramMap.subscribe((params) => {
      const email = params.get("email");
      if (email) {
        const sub = this.customUserService.loadUserByEmail(email).subscribe({
          error: (error: Error) => this.error.set(error.message),
          complete: () => {
            const refreshed = this.userInfo();
            if (refreshed?.userId) {
              this.loadOrdersByUserId(refreshed.userId);
              //this.loadGiftcards(refreshed.userId);
              this.checkIfUserIsAdmin(refreshed.userType);
            }
          },
        });

        this.destroyRef.onDestroy(() => sub.unsubscribe());
      }
    });
      this.checkIfUserIsAdmin2();
  }

  protected switchTab(tab: "purchased" | "used") {
    this.activeTab = tab;
  }

  protected loadOrdersByUserId(userId: number) {
    this.orderService.loadOrdersByUserId(userId);
  }

  protected loadGiftcards(userId: number): void {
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

  protected trackByOrderItemId(_: number, item: any) {
    return item.orderItemId;
  }

  protected formatExpiryDate(date: string): string {
    return new Date(date).toLocaleDateString();
  }

  protected formatOrderDate(date: string): string {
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

  protected onLogout() {
    this.loginService.logout();
    this.router.navigate(["/login"]);
  }

  protected checkIfUserIsAdmin(userType: string) {
    console.log(userType);
    if (userType === "admin") {
      this.userIsAdmin = true;
    } else {
      this.userIsAdmin = false;
    }
  }

  protected checkIfUserIsAdmin2() {
    const user = this.userInfo();
    const userType = user?.userType;

    if (userType === "admin") {
      this.userIsAdmin = true;
    } else {
      this.userIsAdmin = false;
    }
  }

  protected navigateToAdminpanel() {
    this.router.navigate(["/adminpanel"]);
  }

  protected getProductName(productId: number): string {
    return this.productNameMap.get(productId) || "Loading...";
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
