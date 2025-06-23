import {Component, DestroyRef, inject, Input, OnInit} from '@angular/core';
import {ProductCardComponent} from '../product-card/product-card.component';
import {Product} from '../../models/product';
import {ProductService} from '../../services/product.service';
import {RouterLink} from '@angular/router';
import {CartService} from '../../services/cart.service';
import {ImageSliderComponent} from '../image-slider/image-slider.component';
import {TranslatePipe} from '@ngx-translate/core';
import {NgIf} from "@angular/common";

@Component({
  selector: 'app-product',
    imports: [
        ProductCardComponent,
        RouterLink,
        ImageSliderComponent,
        TranslatePipe,
        NgIf,
    ],
  templateUrl: './product.component.html',
  standalone: true,
  styleUrl: './product.component.scss'
})
export class ProductComponent implements OnInit {
  @Input({required: true}) product!: Product;
  private productService= inject(ProductService);
  protected products = this.productService.getProducts();

  private cartService = inject(CartService);
  private destroyRef = inject(DestroyRef);

    productIsNotGiftcard: boolean = true;

  ngOnInit() {
    this.productService.loadProducts();

    //ervoor zorgen dat dit gecalled wordt per product
    if(this.product.isGiftcard != undefined){
        this.productIsNotGiftcard = !this.product.isGiftcard;
    }
  }

  onSelectBuyNow(product: Product){
    this.cartService.addToCart(product);
  }

  checkIfProductIsGiftcard(){

  }

// checkIfUserIsAdmin(userType: string) {
//     console.log(userType);
//     if (userType === "admin") {
//         this.userIsAdmin = true;
//     } else {
//         this.userIsAdmin = false;
//     }
// }

// checkIfUserIsAdmin2() {
//     const user = this.userInfo();
//     const userType = user?.userType;
//
//     // console.log(user);
//     // console.log(userType);
//
//     if (userType === "admin") {
//         this.userIsAdmin = true;
//     } else {
//         this.userIsAdmin = false;
//     }
// }
}
