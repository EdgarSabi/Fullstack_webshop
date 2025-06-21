import { Component, computed, inject, OnInit, signal } from "@angular/core";
import { RouterLink } from "@angular/router";
import { CartService } from "../../services/cart.service";
import { CartItemComponent } from "../cart-item/cart-item.component";
import { LoginService } from "../../services/login.service";
import { GiftcardService } from "../../services/giftcard.service";
import { BehaviorSubject, switchMap, tap } from "rxjs";
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";
import { AppliedGiftcard } from "../../models/applied-giftcard";
import {CartItemVariantComponent} from "../cart-item-variant/cart-item-variant.component";
import { TranslatePipe } from "@ngx-translate/core";

@Component({
  selector: "app-cart",
  imports: [RouterLink, CartItemComponent, CommonModule, FormsModule, CartItemVariantComponent, TranslatePipe],
  templateUrl: "./cart.component.html",
  styleUrl: "./cart.component.scss",
})
export class CartComponent implements OnInit {
  private cartService = inject(CartService);
  totalPrice = computed(() => this.cartService.getCartCount());
  protected cartItems = this.cartService.getCartItems();
  protected giftcardCode = "";
  protected appliedGiftcards = this.cartService.getAppliedGiftcards();
  protected giftcardDiscount = this.cartService.getGiftcardDiscount();
  protected finalTotal = computed(() => this.cartService.getFinalTotal());
  protected giftcardMessage = signal<string>("");
  protected giftcardError = signal<boolean>(false);
  protected cartItemVariants= this.cartService.getVariantCartItems();

  constructor(
    private giftcardService: GiftcardService,
    private loginService: LoginService
  ) {}

  ngOnInit() {
    this.cartService.loadCartFromLocalStorage();
    this.cartService.loadVariantCartFromLocalStorage();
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
                this.giftcardMessage.set(
                  `Gift card valid! Amount will be applied at checkout.`
                );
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
