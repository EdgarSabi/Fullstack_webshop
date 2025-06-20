import {Component, inject, OnInit} from '@angular/core';
import {AdminpanelProductComponent} from "../../products/adminpanel-product/adminpanel-product.component";
import {ProductService} from "../../services/product.service";
import {RouterLink} from "@angular/router";

@Component({
  selector: 'app-adminpanel-all-products',
  imports: [
    AdminpanelProductComponent,
    RouterLink
  ],
  templateUrl: './adminpanel-all-products.component.html',
  styleUrl: './adminpanel-all-products.component.scss'
})
export class AdminpanelAllProductsComponent implements OnInit {

  private productService= inject(ProductService);
  protected products = this.productService.getProducts();

  ngOnInit() {
    this.productService.loadProducts();
  }

}
