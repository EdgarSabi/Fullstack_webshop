import {Component, inject, OnInit, signal} from '@angular/core';
import {ProductService} from '../../services/product.service';
import {ActivatedRoute} from '@angular/router';
import {CartService} from '../../services/cart.service';
import {ImageSliderComponent} from '../image-slider/image-slider.component';
import {TranslatePipe} from '@ngx-translate/core';
import {Variant} from "../../models/variant";
import {VariantService} from "../../services/variant.service";
import {CommonModule} from "@angular/common";
import {MatSnackBar, MatSnackBarModule} from '@angular/material/snack-bar';

@Component({
  selector: 'app-product-detail',
  imports: [
    ImageSliderComponent,
    TranslatePipe,
    CommonModule,
    MatSnackBarModule
  ],
  templateUrl: './product-detail.component.html',
  standalone: true,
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

  constructor(private snackBar: MatSnackBar,) {
  }

  // ngOnInit()  {
  //
  //   this.route.paramMap.subscribe((params) => {
  //     const id = params.get('id');
  //
  //     if (id) {
  //       this.productId.set(+id);
  //       this.productService.loadProductById(this.productId()!)
  //     } else {
  //       console.error('Ongeldige productId in route:', id);
  //     }
  //   });
  // }

  ngOnInit() {
    this.route.paramMap.subscribe((params) => {
      const id = params.get('id');

      if (id) {
        this.productId.set(+id);
        this.productService.loadProductById(this.productId()!);

        // Small delay to ensure the product is loaded before patching variants
        setTimeout(() => {
          const prod = this.product();
          if (prod && prod.variants) {
            prod.variants.forEach(variant => {
              if (!variant.productId) {
                variant.productId = prod.productId; // Patch missing productId
              }
            });
          }
        }, 100); // 100ms delay
      } else {
        console.error('Ongeldige productId in route:', id);
      }
    });
  }



  onSelectBuyVariantNow(variant: Variant): void {
    if (!variant || variant.variantId == null) {
      console.warn("Attempted to add an invalid variant to cart", variant);
      return;
    }

    // if(variant.productId == null) {
    //   console.warn("Attempted to add an invalid variant to cart but productId was null", variant);
    //   return;
    // }
    //
    // if(variant.productId == undefined){
    //   console.warn("Attempted to add an invalid variant to cart but productId was undefined", variant);
    //   return;
    // }

    if (variant.productId == null && this.product() && this.product()!.productId != null) {
      variant.productId = this.product()!.productId;
    }

    if(variant.productId == null) {
      console.warn("Attempted to add an invalid variant to cart but productId was null", variant);
      return;
    }

    this.cartService.addVariantToCart(variant);
    // alert(`Variant with SKU ${variant.sku} added to cart!`);

    //alert possible after running "ng add @angular/material" in the frontend terminal and choosing azure/blue theme
    //(this last part is optional, but since this was chosen for original install, this would be better for consistency)
    this.snackBar.open(`Variant (SKU: ${variant.sku}) added to cart`, 'Close', {
      duration: 3000, // auto-dismiss after 3 seconds
      verticalPosition: 'top',
      horizontalPosition: 'center',
    });
  }

  onSelectBuyNow(){
    this.cartService.addToCart(this.product()!);
    // alert(`Variant with SKU ${this.product()!.name} added to cart!`);

    //alert possible after running "ng add @angular/material" in the frontend terminal and choosing azure/blue theme
    //(this last part is optional, but since this was chosen for original install, this would be better for consistency)
    this.snackBar.open(`${this.product()!.name} added to cart`, 'Close', {
      duration: 3000, // auto-dismiss after 3 seconds
      verticalPosition: 'top',
      horizontalPosition: 'center',
    });
  }


}
