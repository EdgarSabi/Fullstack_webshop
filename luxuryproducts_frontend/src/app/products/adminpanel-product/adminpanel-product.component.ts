import {Component, DestroyRef, inject, Input, OnInit} from '@angular/core';
import {ImageSliderComponent} from "../image-slider/image-slider.component";
import {AdminpanelProductCardComponent} from "../adminpanel-product-card/adminpanel-product-card.component";
import {Product} from "../../models/product";
import {ProductService} from "../../services/product.service";
import {CartService} from "../../services/cart.service";
import {RouterLink} from "@angular/router";
import {VariantService} from "../../services/variant.service";

@Component({
  selector: 'app-adminpanel-product',
    imports: [
        ImageSliderComponent,
        AdminpanelProductCardComponent,
        RouterLink
    ],
  templateUrl: './adminpanel-product.component.html',
  styleUrl: './adminpanel-product.component.scss'
})
export class AdminpanelProductComponent implements OnInit {
    @Input({required: true}) product!: Product;
    private productService= inject(ProductService);
    private variantService= inject(VariantService);
    protected products = this.productService.getProducts();

    private cartService = inject(CartService);
    private destroyRef = inject(DestroyRef);

    ngOnInit() {
        this.productService.loadProducts();
        // this.productService.getProductById(9);

    }

    onSelectBuyNow(product: Product){
        this.cartService.addToCart(product);
    }

    onSelectDeleteProduct(product: Product){
        const productId = product.productId

        console.log("function 1 works");
        console.log(product)

        this.deleteVariantsByProduct(product);

        // this.productService.deleteProductById(productId).subscribe({
        //     next: () => {
        //         console.log("Product deleted successfully");
        //         this.productService.loadProducts(); // refresh product list after delete
        //     },
        //     error: err => console.error("Failed to delete product", err)
        // });

        if (productId !== undefined) {
            this.productService.deleteProductById(productId).subscribe({
                next: () => {
                    console.log("Product deleted successfully");
                    this.productService.loadProducts();
                },
                error: err => console.error("Failed to delete product", err)
            });
        } else {
            console.error("Product ID is undefined, cannot delete.");
        }

    }

    deleteVariantsByProduct(product: Product){
        console.log("function 2 works")

        this.variantService.deleteVariantsByProduct(product).subscribe({
            next: () => console.log("Deleted variants for product"),
            error: err => console.error("Failed to delete variants", err)
        });
    }

    onClickUpdateSendProductId(productId: number | undefined){

        if (productId !== undefined){
            this.productService.updateProductIdForUpdating(productId);
        }

    }
}
