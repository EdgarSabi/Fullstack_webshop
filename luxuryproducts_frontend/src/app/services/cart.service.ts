import { effect, inject, Injectable, signal } from "@angular/core";
import { Product } from "../models/product";
import { CartItem } from "../models/cartItem";
import { Order } from "../models/order";
import { HttpClient } from "@angular/common/http";
import { User } from "../models/customUser";
import { OrderService } from "./order.service";
import { environment } from "../../environments/environment";
import { BehaviorSubject, switchMap, throwError, forkJoin, Observable, of } from "rxjs";
import { GiftcardService } from "./giftcard.service";
import { AppliedGiftcard } from "../models/applied-giftcard";
import {CartItemVariant} from "../models/cartItemVariant";
import {Variant} from "../models/variant";

@Injectable({
  providedIn: "root",
})
export class CartService {
  private cartItems = signal<CartItem[]>(this.loadCartFromLocalStorage());
  private cartItemVariants = signal<CartItemVariant[]>(this.loadVariantCartFromLocalStorage());
  private orderService = inject(OrderService);
  private httpClient = inject(HttpClient);
  private appliedGiftcards = signal<AppliedGiftcard[]>([]);
  private giftcardDiscount = signal<number>(0);
  private giftcardService = inject(GiftcardService);
  private appliedGiftcardsSubject = new BehaviorSubject<AppliedGiftcard[]>([]);

  private isOrderBeingCreated = false;


  constructor() {
    effect(() => {
      this.saveCartToLocalStorage(this.cartItems());
    });
    effect(() => {
      this.saveVariantCartToLocalStorage(this.cartItemVariants());
    });
    this.loadGiftcardsFromLocalStorage();
    this.loadVariantCartFromLocalStorage();
  }

  public getVariantCartItems(){
    return this.cartItemVariants.asReadonly();
  }

  loadGiftcardsFromLocalStorage() {
    const stored = localStorage.getItem("appliedGiftcards");
    if (stored) {
      const parsed = JSON.parse(stored);
      this.appliedGiftcards.set(parsed);
      this.appliedGiftcardsSubject.next(parsed);
      this.updateGiftcardDiscount();
    }
  }

  public loadVariantCartFromLocalStorage(): CartItemVariant[] {
    const savedVariantCart = localStorage.getItem('variantcart');
    if (!savedVariantCart) return [];
    try {
      const parsed = JSON.parse(savedVariantCart) as CartItemVariant[];
      return parsed.filter(item => item && item.variant && item.variant.variantId != null);
    } catch {
      return [];
    }
  }

  private updateGiftcardDiscount() {
    const totalDiscount = this.appliedGiftcards().reduce(
      (sum, giftcard) => sum + giftcard.currentBalance,
      0
    );
    this.giftcardDiscount.set(totalDiscount);
  }

  public getCartItems() {
    return this.cartItems.asReadonly();
  }

  public loadCartFromLocalStorage(): CartItem[] {
    const savedCart = localStorage.getItem("cart");
    return savedCart ? JSON.parse(savedCart) : [];
  }

  public addToCart(product: Product) {
    const updateCart = [...this.cartItems()];
    const existingItem = updateCart.find(
      (item) => item.product.productId === product.productId
    );

    if (existingItem) {
      existingItem.quantity = existingItem.quantity + 1;
    } else {
      updateCart.push({ id: Date.now(), product, quantity: 1 });
    }
    this.cartItems.set(updateCart);
  }

  public addVariantToCart(variant: Variant) {
    if (!variant || variant.variantId == null) {
      console.warn("Cannot add to cart: variant is null or missing ID", variant);
      return;
    }

    const updateVariantCart = [...this.cartItemVariants()];

    const existingItemVariant = updateVariantCart.find(
        itemVariant => itemVariant.variant && itemVariant.variant.variantId === variant.variantId
    );


    if (existingItemVariant) {
      existingItemVariant.quantity += 1;
    } else {
      updateVariantCart.push({ id: Date.now(), variant, quantity: 1 });
    }

    this.cartItemVariants.set(updateVariantCart);
  }

  public removeFromCart(productId: number) {
    this.cartItems.set(
      this.cartItems().filter((item) => item.product.productId !== productId)
    );
  }

  public removeVariantFromCart(variantId: number) {
    this.cartItemVariants.set(this.cartItemVariants().filter(itemVariant =>
      itemVariant && itemVariant.variant && itemVariant.variant.variantId !== variantId
    ));
  }

  public increaseQuantity(productId: number) {
    this.cartItems.set(
      this.cartItems().map((item) =>
        item.product.productId === productId
          ? { ...item, quantity: item.quantity + 1 }
          : item
      )
    );
  }

  public increaseVariantQuantity(variantId: number) {
    this.cartItemVariants.set(
        this.cartItemVariants().map(itemVariant =>
            itemVariant && itemVariant.variant && itemVariant.variant.variantId === variantId
              ? { ...itemVariant, quantity: itemVariant.quantity + 1 }
              : itemVariant
        )
    );
  }

  public decreaseQuantity(productId: number) {
    this.cartItems.set(
      this.cartItems().map((item) =>
        item.product.productId === productId
          ? { ...item, quantity: item.quantity > 1 ? item.quantity - 1 : 1 }
          : item
      )
    );
  }

  public decreaseVariantQuantity(variantId: number) {
    this.cartItemVariants.set(
        this.cartItemVariants()
            .map(itemVariant =>
                itemVariant && itemVariant.variant && itemVariant.variant.variantId === variantId
                    ? { ...itemVariant, quantity: itemVariant.quantity > 1 ? itemVariant.quantity - 1 : 1 }
                    : itemVariant
            )
    );
  }


  public getCartCount() {
    const cartItems = this.cartItems().reduce((total, item) => total + item.product.price * item.quantity, 0);
    const cartItemVariants = this.cartItemVariants().length > 0 ?
      this.cartItemVariants().reduce((variantTotal, itemVariant) => variantTotal + itemVariant.variant.price * itemVariant.quantity, 0) : 0;
    return cartItems + cartItemVariants;
  }


  public clearCart() {
    this.cartItems.set([]);
    this.cartItemVariants.set([]);
    localStorage.removeItem('cart');
    localStorage.removeItem('variantcart');
  }

public createOrder(user: User, orders: Order[]) {
    if (this.isOrderBeingCreated) {
        console.warn("Order is already being created, skipping duplicate request.");
        return;
    }

    this.isOrderBeingCreated = true;

    console.log('Cart item variants before createOrder:', this.cartItemVariants());
    if (this.cartItemVariants().length > 0) {
        console.log('Variant productId:', this.cartItemVariants()[0].variant.productId);
    }
    const newOrderId = orders.length > 0 ? Math.max(...orders.map(o => o.orderId ?? 0)) + 1 : 1;

    // Calculate the amount to use from each giftcard
    const totalCartAmount = this.getCartCount();
    let remainingAmount = totalCartAmount;
    const giftcardAmounts = new Map<string, number>();

    // Distribute the total amount across giftcards
    for (const giftcard of this.appliedGiftcards()) {
      if (remainingAmount <= 0) break;
      const amountToUse = Math.min(giftcard.currentBalance, remainingAmount);
      giftcardAmounts.set(giftcard.code, amountToUse);
      remainingAmount -= amountToUse;
    }

    const order: Order = {
    orderId: newOrderId,
    userId: user.userId!,
    totalPrice: this.getFinalTotal(),
    date: new Date().toISOString(),
    status: "Pending",
    orderItems: [
      ...this.cartItems().map((item) => ({
        orderItemId: item.id,
        productId: item.product.productId!,
        quantity: item.quantity,
        subtotal: item.product.price * item.quantity,
        variantId: 0,
        retour: false
      })),
      ...(this.cartItemVariants().length > 0 ? this.cartItemVariants().map((itemVariant) => ({
        orderItemId: itemVariant.id,
        productId: itemVariant.variant.productId!,
        variantId: itemVariant.variant.variantId!,
        quantity: itemVariant.quantity,
        subtotal: itemVariant.variant.price * itemVariant.quantity,
        retour: false
      })) : [])
    ],
    appliedGiftcardCode: undefined,
    giftcardAmount: undefined,
    usedGiftcards: this.appliedGiftcards().map(giftcard => ({
      giftcardCode: giftcard.code,
      amountUsed: giftcardAmounts.get(giftcard.code) || 0
    })),
    retour: false
  };

  console.log(order);

    console.log(`Applied Giftcards: ${this.appliedGiftcards().map(g => g.code).join(', ')}`);
    console.log(`Total giftcard discount: ${this.giftcardDiscount()}`);

    if (this.appliedGiftcards().length > 0) {
      // Don't update giftcard balances here, let the backend handle it
      this.httpClient.post<Order>(`${environment.apiUrl}/orders`, order).subscribe({
        next: (response) => {
          console.log("Order created successfully with giftcards!", response);
          this.clearCart();
          this.removeAllGiftcards();
          this.orderService.createOrder(order);
          this.isOrderBeingCreated = false;

        },
        error: (error) => {
          console.error("Failed to create the order:", error);
          this.isOrderBeingCreated = false;
          alert(`Failed to create the order: ${error.error?.message || error.message || "Unknown error occurred"}`);
        }
      });
    } else {
      console.log(`Creating order without any giftcards.`);
      console.log(order);
      this.httpClient.post<Order>(`${environment.apiUrl}/orders`, order).subscribe({
        next: (response) => {
          console.log("Order created successfully without giftcards!", response);
          this.clearCart();
          this.orderService.createOrder(order);
          this.isOrderBeingCreated = false;
        },
        error: (error) => {
          console.error("Failed to create the order:", error);
          this.isOrderBeingCreated = false;
          alert(`Failed to create the order: ${error.error?.message || error.message || "Unknown error occurred"}`);
        }
      });
    }
  }

  private saveCartToLocalStorage(cart: CartItem[]) {
    localStorage.setItem("cart", JSON.stringify(cart));
  }

  private saveVariantCartToLocalStorage(variantcart: CartItemVariant[]) {
    localStorage.setItem('variantcart', JSON.stringify(variantcart));
  }

  public getAppliedGiftcards() {
    return this.appliedGiftcards.asReadonly();
  }

  public getGiftcardDiscount() {
    return this.giftcardDiscount.asReadonly();
  }

  public getFinalTotal() {
    return this.getCartCount() - this.giftcardDiscount();
  }

  public applyGiftcardBalance(code: string, balance: number) {
    const currentGiftcards = [...this.appliedGiftcards()];
    const existingIndex = currentGiftcards.findIndex(g => g.code === code);

    if (existingIndex >= 0) {
      currentGiftcards[existingIndex] = { 
        ...currentGiftcards[existingIndex], 
        currentBalance: balance 
      };
    } else {
      currentGiftcards.push({ code, currentBalance: balance });
    }

    this.appliedGiftcards.set(currentGiftcards);
    this.appliedGiftcardsSubject.next(currentGiftcards);
    this.updateGiftcardDiscount();
    this.saveGiftcardsToLocalStorage();
  }

  public applyGiftcard(code: string): Observable<any> {
    if (this.appliedGiftcards().some(g => g.code === code)) {
      return throwError(() => new Error("This gift card is already applied"));
    }

    return this.giftcardService.getGiftcardBalance(code).pipe(
      switchMap((balanceResponse: number) => {
        const currentTotal = this.getCartCount() - this.giftcardDiscount();
        const amountToApply = Math.min(balanceResponse, currentTotal);

        this.applyGiftcardBalance(code, amountToApply);

        return of({ success: true, message: `Gift card applied with amount: $${amountToApply}` });
      })
    );
  }

  private saveGiftcardsToLocalStorage() {
    localStorage.setItem("appliedGiftcards", JSON.stringify(this.appliedGiftcards()));
  }

  public removeGiftcard(code: string) {
    const currentGiftcards = this.appliedGiftcards().filter(g => g.code !== code);
    this.appliedGiftcards.set(currentGiftcards);
    this.appliedGiftcardsSubject.next(currentGiftcards);
    this.updateGiftcardDiscount();
    this.saveGiftcardsToLocalStorage();
  }

  public removeAllGiftcards() {
    this.appliedGiftcards.set([]);
    this.appliedGiftcardsSubject.next([]);
    this.giftcardDiscount.set(0);
    localStorage.removeItem("appliedGiftcards");
  }
}
