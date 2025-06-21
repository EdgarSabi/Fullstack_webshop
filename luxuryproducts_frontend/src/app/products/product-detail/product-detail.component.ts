import {Component, inject, OnInit, signal} from '@angular/core';
import {ProductService} from '../../services/product.service';
import {ActivatedRoute} from '@angular/router';
import {CartService} from '../../services/cart.service';
import {ImageSliderComponent} from '../image-slider/image-slider.component';
import {TranslatePipe} from '@ngx-translate/core';
import {Variant} from "../../models/variant";
import {VariantService} from "../../services/variant.service";
import {CommonModule} from "@angular/common";

@Component({
  selector: 'app-product-detail',
  imports: [
    ImageSliderComponent,
    TranslatePipe,
    CommonModule
  ],
  templateUrl: './product-detail.component.html',
  styleUrl: './product-detail.component.scss'
})
export class ProductDetailComponent implements OnInit {

  private productService = inject(ProductService);
  private variantService = inject(VariantService);
  private cartService = inject(CartService);

  productId = signal<number | null>(null);
  private route = inject(ActivatedRoute);
  protected product = this.productService.getProduct();

  variantId = signal<number | null>(null);
  protected variant = this.variantService.getVariant();

// ngOnInit() {
//   this.route.paramMap.subscribe((params) => {
//     const productIdParam = params.get('id');
//     const parsedId = Number(productIdParam);
//
//     if (!isNaN(parsedId)) {
//       this.productId.set(parsedId);
//       this.productService.loadProductById(parsedId);
//     } else {
//       console.error('Ongeldige productId in route:', productIdParam);
//     }
//   });
// }

  ngOnInit()  {

    this.route.paramMap.subscribe((params) => {
      const productId = params.get('productId');
      const variantId = params.get('variantId');

      if (productId) {
        this.productId.set(+productId);
        this.productService.loadProductById(this.productId()!)
      } else {
        console.error('Ongeldige productId in route:', productId);
      }

      if (variantId) {
        this.variantId.set(+variantId);
        this.variantService.loadVariantById(this.variantId()!)
      } else {
        console.error('Ongeldige variantId in route:', variantId);
      }
    });

    // this.route.paramMap.subscribe((params) => {
    //   const productId = params.get('productId');
    //   if (productId) {
    //     this.productId.set(+productId);
    //     this.productService.loadProductById(this.productId()!)
    //   } else {
    //   console.error('Ongeldige productId in route:', productId);
    // }
    // });
    //
    // this.route.paramMap.subscribe((params) => {
    //   const variantId = params.get('variantId');
    //   if (variantId) {
    //     this.variantId.set(+variantId);
    //     this.variantService.loadVariantById(this.variantId()!)
    //   } else {
    //     console.error('Ongeldige variantId in route:', variantId);
    //   }
    // });
  }

  onSelectBuyVariantNow(variant: Variant | null): void {
    if (!variant || variant.variantId == null) {
      console.warn("Attempted to add an invalid variant to cart", variant);
      return;
    }
    this.cartService.addVariantToCart(variant);
  }

  onSelectBuyNow(){
    this.cartService.addToCart(this.product()!);
  }


}
