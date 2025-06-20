import {Component, inject, OnInit} from '@angular/core';
import {NgForOf, SlicePipe} from '@angular/common';
import {ProductService} from '../../services/product.service';
import {ProductComponent} from '../product/product.component';
import {TranslatePipe} from '@ngx-translate/core';

@Component({
  selector: 'app-home-new-products',
  imports: [
    ProductComponent,
    SlicePipe,
    TranslatePipe
  ],
  templateUrl: './home-new-products.component.html',
  styleUrl: './home-new-products.component.scss'
})

export class HomeNewProductsComponent implements OnInit {
  private productService= inject(ProductService);
  protected products = this.productService.getProducts();

  ngOnInit() {
    this.productService.loadProducts();
  }
}
