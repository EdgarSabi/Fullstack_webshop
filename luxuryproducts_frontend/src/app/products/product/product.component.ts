import { Component, inject, Input, OnInit, DestroyRef } from "@angular/core";
import { ProductCardComponent } from "../product-card/product-card.component";
import { Product } from "../../models/product";
import { ProductService } from "../../services/product.service";
import { RouterLink } from "@angular/router";
import { CartService } from "../../services/cart.service";
import { ImageSliderComponent } from "../image-slider/image-slider.component";
import { TranslatePipe, TranslateService } from "@ngx-translate/core";
import { NgIf } from "@angular/common";
import { MatSnackBar, MatSnackBarModule } from "@angular/material/snack-bar";
import {CommonModule} from "@angular/common";

@Component({
  selector: 'app-product',
  standalone: true,
  imports: [
    ProductCardComponent,
    RouterLink,
    ImageSliderComponent,
    TranslatePipe,
    NgIf,
    MatSnackBarModule,
    CommonModule
  ],
  templateUrl: './product.component.html',
  styleUrl: './product.component.scss'
})
export class ProductComponent implements OnInit {
  @Input({required: true}) product!: Product;
  @Input() hideBuyButton = false;
  private productService= inject(ProductService);
  protected products = this.productService.getProducts();

  private cartService = inject(CartService);

  productIsNotGiftcard: boolean = true;

  constructor(
    private snackBar: MatSnackBar,
    private translate: TranslateService
  ) {}

  ngOnInit() {
    this.productService.loadProducts();
  }

  onSelectBuyNow(product: Product) {
    this.cartService.addToCart(product);
    const translatedText = this.translate.instant("popup.cart-added");
    const translatedClose = this.translate.instant("popup.close");
    this.snackBar.open(`${product.name} ${translatedText}`, translatedClose, {
      duration: 3000,
      verticalPosition: "top",
      horizontalPosition: "center",
    });
  }

}
