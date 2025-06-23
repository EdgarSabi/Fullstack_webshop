import {Component, inject, OnInit, signal} from '@angular/core';
import {FormControl, FormGroup, FormsModule, ReactiveFormsModule, Validators} from "@angular/forms";
import {Location} from "@angular/common";
import {ActivatedRoute, Router} from "@angular/router";
import {ProductService} from "../../services/product.service";
import {CategoryService} from "../../services/category.service.";
import {Product} from "../../models/product";
import {VariantService} from "../../services/variant.service";

@Component({
  selector: 'app-adminpanel-update-product',
    imports: [
        FormsModule,
        ReactiveFormsModule
    ],
  templateUrl: './adminpanel-update-product.component.html',
  styleUrl: './adminpanel-update-product.component.scss'
})
export class AdminpanelUpdateProductComponent implements OnInit {
    private router = inject(Router);
    private productService = inject(ProductService);
    private categoryService = inject(CategoryService);
    private variantService = inject(VariantService);
    error = signal('');

    protected products = this.productService.getProducts();

    productId2 = signal<number | null>(null);
    private route = inject(ActivatedRoute);
    protected product = this.productService.getProduct();

    variantId = signal<number | null>(null);
    protected variant = this.variantService.getVariant();

    private productIdImport!: number;

    constructor(private location: Location) {
    }

    ngOnInit() {
        console.log("this is the productId that has arrived: " + this.productService.getCurrentProductIdForUpdating())
        this.productIdImport = this.productService.getCurrentProductIdForUpdating();
        console.log(this.productIdImport);
        this.categoryService.loadCategories();
        this.productService.loadProducts();
        this.variantService.loadVariants();

        if (this.productIdImport) {
            this.productService.getProductById(this.productIdImport).subscribe(product => {
                if (product) {
                    this.updateProductForm.patchValue({
                        productId: String(product.productId),
                        name: product.name,
                        manufacturer_code: product.manufacturer_code,
                        price: String(product.price),
                        description: product.description,
                        brand: product.brand,
                        warranty: product.warranty,
                        amount: String(product.amount)
                    });
                } else {
                    this.error.set("Product not found.");
                }
            });
        } else {
            this.error.set("No productId provided.");
        }

        this.route.paramMap.subscribe((params) => {
            const productIdStr = params.get('productId');
            const variantId = params.get('variantId');

            if (variantId) {
                this.variantId.set(+variantId);
                this.variantService.loadVariantById(+variantId);
            }

            if (productIdStr) {
                const productId = +productIdStr;
                this.productId2.set(productId);
            }
        });
    }


    protected updateProductForm = new FormGroup({
        "productId": new FormControl("", [Validators.required, Validators.minLength(1)]),
        "name": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "manufacturer_code": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "price": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "description": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "brand": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "warranty": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "amount": new FormControl("",[Validators.required, Validators.minLength(1)]),

    });
    get productId() {return this.updateProductForm.get("productId");}
    get name() {return this.updateProductForm.get("name");}
    get manufacturer_code() {return this.updateProductForm.get("manufacturer_code");}
    get price() {return this.updateProductForm.get("price");}
    get description() {return this.updateProductForm.get("description");}
    get brand() {return this.updateProductForm.get("brand");}
    get warranty() {return this.updateProductForm.get("warranty");}
    get amount() {return this.updateProductForm.get("amount");}

    onSubmitProductForUpdating() {
        console.log(this.name);
        if (this.updateProductForm.invalid) return;

        const formValue = this.updateProductForm.value;

        const productIdDefined = Number(formValue.productId);

        const product: Product = {
            productId: productIdDefined,
            name: formValue.name!,
            manufacturer_code: formValue.manufacturer_code!,
            price: Number(formValue.price),
            description: formValue.description!,
            brand: formValue.brand!,
            warranty: formValue.warranty!,
            amount: Number(formValue.amount),
            isGiftcard: false
        };

        console.log(product.name);

        this.productService.updateProductById(productIdDefined, product).subscribe({
            next: (updatedProduct) => {
                console.log('Product updated:', updatedProduct);
                this.router.navigate(['/adminpanel']);
            },
            error: (err) => console.error('Failed to update product:', err)
        });
    }

    goBack(){
        this.location.back();
    }
}
