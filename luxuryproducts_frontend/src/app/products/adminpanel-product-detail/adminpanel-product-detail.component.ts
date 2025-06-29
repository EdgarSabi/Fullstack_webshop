import {Component, inject, OnInit, signal} from '@angular/core';
import {KeyValuePipe, NgForOf, NgIf, Location} from "@angular/common";
import {ProductService} from "../../services/product.service";
import {VariantService} from "../../services/variant.service";
import {CartService} from "../../services/cart.service";
import {ActivatedRoute, RouterLink} from "@angular/router";
import {Variant} from "../../models/variant";
import {MatSnackBar, MatSnackBarModule} from "@angular/material/snack-bar";
import {ImageSliderComponent} from '../image-slider/image-slider.component';

@Component({
  selector: 'app-adminpanel-product-detail',
    imports: [
        KeyValuePipe,
        NgForOf,
        NgIf,
        RouterLink,
        MatSnackBarModule,
        ImageSliderComponent
    ],
  templateUrl: './adminpanel-product-detail.component.html',
  styleUrl: './adminpanel-product-detail.component.scss'
})
export class AdminpanelProductDetailComponent implements OnInit {
    private productService = inject(ProductService);
    private variantService = inject(VariantService);
    private cartService = inject(CartService);

    productId = signal<number | null>(null);
    private route = inject(ActivatedRoute);
    protected product = this.productService.getProduct();

    variantId = signal<number | null>(null);
    protected variant = this.variantService.getVariant();

    public disabled: boolean = true;

    constructor(private snackBar: MatSnackBar, private location: Location) {
    }

    ngOnInit()  {

        this.route.paramMap.subscribe((params) => {
            const productId = params.get('productId');
            const variantId = params.get('variantId');

            if (productId) {
                this.productId.set(+productId);
                this.productService.loadProductById(+productId);
            }

            if (variantId) {
                this.variantId.set(+variantId);
                this.variantService.loadVariantById(+variantId);
            }
        });

        this.variantService.loadVariants();
    }

    logThis(variant: Variant): void {
        console.log("pressed", variant);
    }

    onSelectBuyVariantNow(variant: Variant | null): void {
        if (!variant || variant.variantId == null) {
            console.warn("Attempted to add an invalid variant to cart", variant);
            return;
        }
        this.cartService.addVariantToCart(variant);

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
    }

    onSelectDeleteVariant(variant: Variant | null): void {
        if (!variant || variant.variantId == null) {
            console.warn("Attempted to delete an invalid variant to cart", variant);
            return;
        }

        const variantId = variant.variantId!;
        this.variantService.deleteVariantById(variantId).subscribe({
            next: () => {
                console.log("Variant deleted successfully");
                this.productService.loadProductById(this.productId()!); // refresh product with variant list after delete
            },
            error: err => console.error("Failed to delete variant", err)
        });
    }

    onClickUpdateSendVariantId(variantId: number | undefined) {
        if (variantId !== undefined){
            this.variantService.updateVariantIdForUpdating(variantId);
        }
    }

    goBack(): void {
        this.location.back();
    }
}
