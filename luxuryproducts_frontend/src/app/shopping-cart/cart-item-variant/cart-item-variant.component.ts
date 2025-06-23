import {Component, inject, Input, OnInit} from '@angular/core';
import {CartItemVariant} from "../../models/cartItemVariant";
import {CartService} from "../../services/cart.service";

@Component({
  selector: 'app-cart-item-variant',
  imports: [],
  templateUrl: './cart-item-variant.component.html',
  styleUrl: './cart-item-variant.component.scss'
})
export class CartItemVariantComponent implements OnInit {
  @Input({required:true}) itemVariant!: CartItemVariant;
  private cartService = inject(CartService);
  protected cartVariantItems = this.cartService.getVariantCartItems();

  ngOnInit() {
    this.cartService.loadVariantCartFromLocalStorage()
  }

  removeItemVariant(variantId: number) {
    this.cartService.removeVariantFromCart(variantId)
  }

  increaseVariantQuantity(variantId: number) {
    this.cartService.increaseVariantQuantity(variantId)
  }
  decreaseVariantQuantity(variantId: number) {
    this.cartService.decreaseVariantQuantity(variantId)
  }
}
