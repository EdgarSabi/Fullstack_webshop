import { Component, computed, inject, OnInit, signal } from "@angular/core";
import { RouterLink } from "@angular/router";
import { CartService } from "../../services/cart.service";
import { CartItemComponent } from "../cart-item/cart-item.component";
import { GiftcardService } from "../../services/giftcard.service";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import {CartItemVariantComponent} from "../cart-item-variant/cart-item-variant.component";
import { TranslatePipe } from "@ngx-translate/core";
import { CustomUserService } from "../../services/customUser.service.";
import { Giftcard } from "../../models/giftcard";

@Component({
  selector: "app-cart",
  imports: [RouterLink, CartItemComponent, CommonModule, FormsModule, CartItemVariantComponent, TranslatePipe],
  templateUrl: "./cart.component.html",
  styleUrl: "./cart.component.scss",
})
export class CartComponent implements OnInit {
  private cartService = inject(CartService);
  private customUserService = inject(CustomUserService);

  totalPrice = computed(() => this.cartService.getCartCount());
  protected cartItems = this.cartService.getCartItems();
  protected giftcardCode = "";
  protected appliedGiftcards = this.cartService.getAppliedGiftcards();
  protected giftcardDiscount = this.cartService.getGiftcardDiscount();
  protected finalTotal = computed(() => this.cartService.getFinalTotal());
  protected giftcardMessage = signal<string>("");
  protected giftcardError = signal<boolean>(false);
  protected cartItemVariants= this.cartService.getVariantCartItems();

  // For My Giftcards button
  protected showMyGiftcards = signal<boolean>(false);
  protected userGiftcards = signal<Giftcard[]>([]);
  protected loadingGiftcards = signal<boolean>(false);
  protected giftcardError2 = signal<string>("");
  protected userInfo = this.customUserService.getUserInfo();

  constructor(
    private giftcardService: GiftcardService,
  ) {}

  ngOnInit() {
    this.cartService.loadCartFromLocalStorage();
    this.cartService.loadVariantCartFromLocalStorage();
  }

  toggleMyGiftcards() {
    if (!this.showMyGiftcards()) {
      this.loadUserGiftcards();
    }
    this.showMyGiftcards.update(value => !value);
  }

  loadUserGiftcards() {
    const user = this.userInfo();
    if (!user?.userId) {
      this.giftcardError2.set("Please log in to view your gift cards");
      return;
    }

    this.loadingGiftcards.set(true);
    this.giftcardError2.set("");

    this.giftcardService.getPurchasedGiftcards(user.userId).subscribe({
      next: (giftcards) => {
        const activeGiftcards = giftcards.filter(card => card.active);
        this.userGiftcards.set(activeGiftcards);
        this.loadingGiftcards.set(false);
      },
      error: (error) => {
        console.error("Error loading gift cards:", error);
        this.giftcardError2.set("Failed to load your gift cards");
        this.loadingGiftcards.set(false);
      }
    });
  }

  formatExpiryDate(date: string): string {
    return new Date(date).toLocaleDateString();
  }

  applyGiftcardFromList(code: string) {
    this.giftcardCode = code;
    this.applyGiftcard();
    this.showMyGiftcards.set(false);
  }

  removeAllItemsFromCart() {
    this.cartService.clearCart();
  }

  applyGiftcard() {
    if (this.giftcardCode) {
      this.giftcardService.validateGiftcard(this.giftcardCode).subscribe({
        next: (isValid) => {
          if (isValid) {
            if (this.appliedGiftcards().some(g => g.code === this.giftcardCode)) {
              this.giftcardMessage.set("This gift card is already applied");
              this.giftcardError.set(true);
              return;
            }

            this.cartService.applyGiftcard(this.giftcardCode).subscribe({
              next: (result) => {
                this.giftcardError.set(false);
                this.giftcardCode = "";
              },
              error: (error) => {
                this.giftcardMessage.set(
                  error.message || "Error applying gift card"
                );
                this.giftcardError.set(true);
              },
            });
          } else {
            this.giftcardMessage.set("Invalid gift card code");
            this.giftcardError.set(true);
          }
        },
        error: (error) => {
          this.giftcardMessage.set("Error validating gift card");
          this.giftcardError.set(true);
        },
      });
    }
  }

  removeGiftcard(code: string) {
    this.cartService.removeGiftcard(code);
  }

  removeAllGiftcards() {
    this.cartService.removeAllGiftcards();
  }
}
