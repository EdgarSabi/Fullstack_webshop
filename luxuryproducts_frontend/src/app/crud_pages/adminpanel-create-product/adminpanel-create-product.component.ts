import {Component, DestroyRef, inject, OnInit, signal} from '@angular/core';
import {FormControl, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {Router, RouterLink} from "@angular/router";
import {LoginService} from "../../services/login.service";
import {CustomUserService} from "../../services/customUser.service.";
import {CartService} from "../../services/cart.service";
import {OrderService} from "../../services/order.service";
import {Product} from "../../models/product";
import {ProductService} from "../../services/product.service";
import {CategoryService} from "../../services/category.service.";
import {ProductCategory} from "../../models/productCategory";
import {VariantService} from "../../services/variant.service";
import {Variant} from "../../models/variant";

@Component({
  selector: 'app-adminpanel-create-product',
    imports: [
        ReactiveFormsModule,
        RouterLink
    ],
  templateUrl: './adminpanel-create-product.component.html',
  styleUrl: './adminpanel-create-product.component.scss'
})
export class AdminpanelCreateProductComponent implements OnInit {
    private router = inject(Router);
    private loginService = inject(LoginService);
    private customUserService = inject(CustomUserService);
    private productService = inject(ProductService);
    // private categoryService = inject(CategoryService);
    private cartService = inject(CartService);
    private orderService = inject(OrderService);
    protected user = this.customUserService.getUserInfo();
    error = signal('');
    protected loginRequest = false
    private destroyRef = inject(DestroyRef);


    protected createProductForm = new FormGroup({
        "name": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "manufacturer_code": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "price": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "description": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "brand": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "warranty": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "amount": new FormControl("",[Validators.required, Validators.minLength(1)]),
        // "categoryId": new FormControl("",[Validators.required, Validators.minLength(1)]),

    });
    get name() {return this.createProductForm.get("name");}
    get manufacturer_code() {return this.createProductForm.get("manufacturer_code");}
    get price() {return this.createProductForm.get("price");}
    get description() {return this.createProductForm.get("description");}
    get brand() {return this.createProductForm.get("brand");}
    get warranty() {return this.createProductForm.get("warranty");}
    get amount() {return this.createProductForm.get("amount");}
    // get categoryId() {return this.createProductForm.get("categoryId");}

    ngOnInit() {
        // this.categoryService.loadCategories();
        // const category = this.categoryService.getProductCategoryById(9);

    }

    onSubmitProductForCreation() {
        if (this.createProductForm.invalid) return;

        const formValue = this.createProductForm.value;
        // const categoryId = Number(formValue.categoryId); // parse to number if it's from input

        const variants: Variant[] = [];

        const product: Product = {
            name: formValue.name!,
            manufacturer_code: formValue.manufacturer_code!,
            price: Number(formValue.price),
            description: formValue.description!,
            brand: formValue.brand!,
            warranty: formValue.warranty!,
            amount: Number(formValue.amount),
            isGiftcard: false,
            // variants: variants,
            // categoryId: categoryId,
        };

        this.productService.createProduct(product).subscribe({
            next: (createdProduct) => {
                console.log('Product created:', createdProduct);
                this.router.navigate(['/adminpanel']);
            },
            error: (err) => console.error('Failed to create product:', err)
        });

        this.createProductForm.reset();

        // this.categoryService.getProductCategoryById(categoryId).subscribe({
        //     next: (category) => {
        //         const product: Product = {
        //             name: formValue.name!,
        //             manufacturer_code: formValue.manufacturer_code!,
        //             price: Number(formValue.price),
        //             description: formValue.description!,
        //             brand: formValue.brand!,
        //             warranty: formValue.warranty!,
        //             amount: Number(formValue.amount),
        //             productCategory: category,
        //             variants: variants
        //         };
        //
        //         this.productService.createProduct(product).subscribe({
        //             next: (createdProduct) => {
        //                 console.log('Product created:', createdProduct);
        //                 this.router.navigate(['/adminpanel']);
        //             },
        //             error: (err) => console.error('Failed to create product:', err)
        //         });
        //
        //         this.createProductForm.reset();
        //     },
        //     error: (err) => {
        //         console.error('Failed to load category:', err);
        //         this.error.set('Invalid Category ID');
        //     }
        // });
    }



    onLoginButton() {
        this.router.navigate(['/login']);
    }

    onRegisterButton() {
        this.router.navigate(['/register']);
    }
}
