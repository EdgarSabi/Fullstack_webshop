import {Component, DestroyRef, inject, Input, OnInit} from '@angular/core';
import {ImageSliderComponent} from "../image-slider/image-slider.component";
import {AdminpanelProductCardComponent} from "../adminpanel-product-card/adminpanel-product-card.component";
import {Product} from "../../models/product";
import {ProductService} from "../../services/product.service";
import {CartService} from "../../services/cart.service";
import {RouterLink} from "@angular/router";
import {VariantService} from "../../services/variant.service";
import { TranslateModule, TranslateService } from '@ngx-translate/core';
import {Observable, switchMap} from "rxjs";
import {Variant} from "../../models/variant";

@Component({
  selector: 'app-adminpanel-product',
    imports: [
        ImageSliderComponent,
        AdminpanelProductCardComponent,
        RouterLink, TranslateModule
    ],
  templateUrl: './adminpanel-product.component.html',
  styleUrl: './adminpanel-product.component.scss'
})
export class AdminpanelProductComponent implements OnInit {
    @Input({required: true}) product!: Product;
    private productService= inject(ProductService);
    private variantService= inject(VariantService);
    private translateService = inject(TranslateService);
    protected products = this.productService.getProducts();

    private variant!: Variant;

    deletingProductIds = new Set<number>();

    ngOnInit() {
        this.productService.loadProducts();

    }

    onSelectDeleteProduct(product: Product) {
        const productId = product.productId;

        if (productId === undefined) {
            console.error("Product ID is undefined, cannot delete.");
            return;
        }

        this.translateService.get('popup.confirm-delete').subscribe((confirmMessage: string) => {
            if (confirm(confirmMessage)) {
                this.deletingProductIds.add(productId);

                if (product.isGiftcard) {
                    // For giftcards, don't check for variants
                    this.productService.deleteProductById(productId).subscribe({
                        next: () => {
                            console.log("Giftcard product deleted successfully");
                            this.productService.loadProducts();
                            this.deletingProductIds.delete(productId);
                        },
                        error: err => {
                            console.error("Failed to delete giftcard product", err);
                            this.deletingProductIds.delete(productId);
                        }
                    });
                } else {
                    this.variantService.getVariantByProductId(productId).subscribe(variant => {
                        this.variant = variant;
                        console.log("variants: ", variant);
                    });

                    if (this.variant !== undefined) {
                        this.variantService.deleteVariantsByProduct(product).pipe(
                            switchMap(() => this.productService.deleteProductById(productId))
                        ).subscribe({
                            next: () => {
                                console.log("Product and variants deleted successfully");
                                this.productService.loadProducts();
                                this.deletingProductIds.delete(productId);
                            },
                            error: err => {
                                console.error("Failed to delete product or variants", err)
                                this.deletingProductIds.delete(productId);
                            }
                        });
                    } else {
                        this.productService.deleteProductById(productId).subscribe({
                            next: () => {
                                console.log("Product deleted successfully");
                                this.productService.loadProducts();
                                this.deletingProductIds.delete(productId);
                            },
                            error: err => {
                                console.error("Failed to delete product", err);
                                this.deletingProductIds.delete(productId);
                            }
                        });
                    }
                }
            }
        });
    }

    isDeleting(productId: number | undefined): boolean {
        return productId !== undefined && this.deletingProductIds.has(productId);
    }

    onClickUpdateSendProductId(productId: number | undefined){

        if (productId !== undefined){
            this.productService.updateProductIdForUpdating(productId);
        }

    }
}
