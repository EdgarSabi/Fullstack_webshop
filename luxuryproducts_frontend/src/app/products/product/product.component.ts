import {Component, inject, Input, OnInit} from '@angular/core';
import {ProductCardComponent} from '../product-card/product-card.component';
import {Product} from '../../models/product';
import {ProductService} from '../../services/product.service';
import {RouterLink} from '@angular/router';
import {CartService} from '../../services/cart.service';
import {ImageSliderComponent} from '../image-slider/image-slider.component';
import {TranslatePipe, TranslateService} from '@ngx-translate/core';
import {NgIf} from "@angular/common";
import {MatSnackBar, MatSnackBarModule} from "@angular/material/snack-bar";

@Component({
  selector: 'app-product',
    imports: [
        ProductCardComponent,
        RouterLink,
        ImageSliderComponent,
        TranslatePipe,
        NgIf,
        MatSnackBarModule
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

  productIsNotGiftcard: boolean = true;

    constructor(private snackBar: MatSnackBar, private translate: TranslateService) {
    }

  ngOnInit() {
    this.productService.loadProducts();

    // //ervoor zorgen dat dit gecalled wordt per product
    // if(this.product.isGiftcard != undefined){
    //     this.productIsNotGiftcard = !this.product.isGiftcard;
    // }
    // console.log(this.product);
  }

  onSelectBuyNow(product: Product){
    this.cartService.addToCart(product);
    const translatedText = this.translate.instant('popup.cart-added');
  const translatedClose = this.translate.instant('popup.close');

    //alert possible after running "ng add @angular/material" in the frontend terminal and choosing azure/blue theme
    //(this last part is optional, but since this was chosen for original install, this would be better for consistency)

  this.snackBar.open(`${product.name} ${translatedText}`, translatedClose, {
    duration: 3000,
    verticalPosition: 'top',
    horizontalPosition: 'center',
  });
  }

  // checkIfProductIsGiftcard(){
  //
  // }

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
