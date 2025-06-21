import {Component, inject, OnInit, signal} from '@angular/core';
import {ProductService} from '../../services/product.service';
import {ActivatedRoute} from '@angular/router';
import {CartService} from '../../services/cart.service';
import {ImageSliderComponent} from '../image-slider/image-slider.component';
import {TranslatePipe} from '@ngx-translate/core';

@Component({
  selector: 'app-product-detail',
  imports: [
    ImageSliderComponent,
    TranslatePipe
  ],
  templateUrl: './product-detail.component.html',
  styleUrl: './product-detail.component.scss'
})
export class ProductDetailComponent implements OnInit {

  private productService = inject(ProductService);
  private cartService = inject(CartService);

  productId = signal<number | null>(null);
  private route = inject(ActivatedRoute);
  protected product = this.productService.getProduct();

ngOnInit() {
  this.route.paramMap.subscribe((params) => {
    const productIdParam = params.get('id');
    const parsedId = Number(productIdParam);

    if (!isNaN(parsedId)) {
      this.productId.set(parsedId);
      this.productService.loadProductById(parsedId);
    } else {
      console.error('Ongeldige productId in route:', productIdParam);
    }
  });
}

  onSelectBuyNow(){
    this.cartService.addToCart(this.product()!);
  }


}
