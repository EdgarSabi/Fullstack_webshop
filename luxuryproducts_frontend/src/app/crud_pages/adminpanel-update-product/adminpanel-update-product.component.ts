import {Component, DestroyRef, inject, OnInit, signal} from '@angular/core';
import {FormControl, FormGroup, FormsModule, ReactiveFormsModule, Validators} from "@angular/forms";
import {Location} from "@angular/common";
import {ActivatedRoute, Router, RouterLink} from "@angular/router";
import {LoginService} from "../../services/login.service";
import {CustomUserService} from "../../services/customUser.service.";
import {ProductService} from "../../services/product.service";
import {CategoryService} from "../../services/category.service.";
import {CartService} from "../../services/cart.service";
import {OrderService} from "../../services/order.service";
import {Variant} from "../../models/variant";
import {Product} from "../../models/product";
import {ProductCategory} from "../../models/productCategory";
import {VariantService} from "../../services/variant.service";
import {AdminpanelRequestProductComponent} from "../adminpanel-request-product/adminpanel-request-product.component";

@Component({
  selector: 'app-adminpanel-update-product',
    imports: [
        FormsModule,
        ReactiveFormsModule
        // RouterLink
    ],
  templateUrl: './adminpanel-update-product.component.html',
  styleUrl: './adminpanel-update-product.component.scss'
})
export class AdminpanelUpdateProductComponent implements OnInit {
    private router = inject(Router);
    private customUserService = inject(CustomUserService);
    private productService = inject(ProductService);
    private categoryService = inject(CategoryService);
    private variantService = inject(VariantService);
    protected user = this.customUserService.getUserInfo();
    error = signal('');

    protected products = this.productService.getProducts();

    categoryId2 = signal<number | null>(null);
    protected category = this.categoryService.getCategory();

    productId2 = signal<number | null>(null);
    private route = inject(ActivatedRoute);
    protected product = this.productService.getProduct();

    variantId = signal<number | null>(null);
    protected variant = this.variantService.getVariant();

    private productIdImport!: number;

    private productIdInput: number = 1;

    protected productForPlaceholders?: Product;

    constructor(private location: Location) {
    }

    // public productId_ph!: number;
    // public name_ph!: string;
    // public manufacturer_code_ph!: string;
    // public price_ph!: number;
    // public description_ph!: string;
    // public brand_ph!: string;
    // public warranty_ph!: string;
    // public amount_ph!: number;
    // public categoryId_ph!: number;

    // ngOnInit() {
    //     this.categoryService.loadCategories();
    //     this.productService.loadProducts();
    //     this.variantService.loadVariants();
    //     // const category = this.categoryService.getProductCategoryById(9);
    //     this.route.paramMap.subscribe((params) => {
    //         const categoryId2 = params.get("categoryId2");
    //         const productId2 = params.get('productId');
    //         const variantId = params.get('variantId');
    //
    //         if (categoryId2) {
    //             this.categoryId2.set(+categoryId2);
    //             this.categoryService.loadCategoryById(+categoryId2);
    //         }
    //
    //         if (productId2) {
    //             this.productId2.set(+productId2);
    //             this.productService.loadProductById(+productId2);
    //         }
    //
    //         if (variantId) {
    //             this.variantId.set(+variantId);
    //             this.variantService.loadVariantById(+variantId);
    //         }
    //     });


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
                        // categoryId: String(product.categoryId),
                    });
                } else {
                    this.error.set("Product not found.");
                }
                // console.log(product.productCategory?.categoryId);
                // console.log(product.categoryId);
            });
        } else {
            this.error.set("No productId provided.");
        }

        this.route.paramMap.subscribe((params) => {
            // const categoryId2 = params.get("categoryId2");
            const productIdStr = params.get('productId');
            const variantId = params.get('variantId');

            // if (categoryId2) {
            //     this.categoryId2.set(+categoryId2);
            //     this.categoryService.loadCategoryById(+categoryId2);
            // }

            if (variantId) {
                this.variantId.set(+variantId);
                this.variantService.loadVariantById(+variantId);
            }

            if (productIdStr) {
                const productId = +productIdStr;
                this.productId2.set(productId);

                // Load the product and assign values for placeholders
                // this.productService.getProductById(this.productIdImport).subscribe(product => {
                //     if (product) {
                //         this.updateProductForm.patchValue({
                //             productId: String(product.productId),
                //             name: product.name,
                //             manufacturer_code: product.manufacturer_code,
                //             price: String(product.price),
                //             description: product.description,
                //             brand: product.brand,
                //             warranty: product.warranty,
                //             amount: String(product.amount),
                //             categoryId: String(product.categoryId)
                //         });
                //     } else {
                //         this.error.set("Product not found.");
                //     }
                // });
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
        // "categoryId": new FormControl("",[Validators.required, Validators.minLength(1)]),

    });
    get productId() {return this.updateProductForm.get("productId");}
    get name() {return this.updateProductForm.get("name");}
    get manufacturer_code() {return this.updateProductForm.get("manufacturer_code");}
    get price() {return this.updateProductForm.get("price");}
    get description() {return this.updateProductForm.get("description");}
    get brand() {return this.updateProductForm.get("brand");}
    get warranty() {return this.updateProductForm.get("warranty");}
    get amount() {return this.updateProductForm.get("amount");}
    // get categoryId() {return this.updateProductForm.get("categoryId");}

    onSubmitProductForUpdating() {
        console.log(this.name);
        if (this.updateProductForm.invalid) return;

        const formValue = this.updateProductForm.value;
        // const categoryId = Number(formValue.categoryId); // parse to number if it's from input

        const variants: Variant[] = [];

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
            // categoryId: categoryId,
        };

        console.log(product.name);

        this.productService.updateProductById(productIdDefined, product).subscribe({
            next: (updatedProduct) => {
                console.log('Product updated:', updatedProduct);
                this.router.navigate(['/adminpanel']);
            },
            error: (err) => console.error('Failed to update product:', err)
        });

        // this.updateProductForm.reset(); // toevoegen als aparte resetknop?
    }

    goBack(){
        this.location.back();
    }
}
