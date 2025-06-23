import {Component, DestroyRef, inject, Input, OnInit, signal} from '@angular/core';
import {FormControl, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {Router, RouterLink} from "@angular/router";
import {LoginService} from "../../services/login.service";
import {CustomUserService} from "../../services/customUser.service.";
import {ProductService} from "../../services/product.service";
import {CategoryService} from "../../services/category.service.";
import {CartService} from "../../services/cart.service";
import {OrderService} from "../../services/order.service";
import {Variant} from "../../models/variant";
import {Product} from "../../models/product";
import {VariantService} from "../../services/variant.service";
import {Location} from "@angular/common";

@Component({
  selector: 'app-adminpanel-create-variant',
    imports: [
        ReactiveFormsModule
    ],
  templateUrl: './adminpanel-create-variant.component.html',
  styleUrl: './adminpanel-create-variant.component.scss'
})
export class AdminpanelCreateVariantComponent implements OnInit {
    @Input({required: true}) product!: Product;
    private router = inject(Router);
    private variantService = inject(VariantService);
    private productService = inject(ProductService);
    error = signal('');

    constructor(private location: Location){

    }

    protected createVariantForm = new FormGroup({
        "sku": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "price": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "currency": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "stock": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "productId": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "attributeKey1": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "attributeValue1": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "attributeKey2": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "attributeValue2": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "attributeKey3": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "attributeValue3": new FormControl("",[Validators.required, Validators.minLength(1)])

    });
    get sku() {return this.createVariantForm.get("sku");}
    get price() {return this.createVariantForm.get("price");}
    get currency() {return this.createVariantForm.get("currency");}
    get stock() {return this.createVariantForm.get("stock");}
    get productId() {return this.createVariantForm.get("productId");}
    get attributeKey1() {return this.createVariantForm.get("attributeKey1");}
    get attributeValue1() {return this.createVariantForm.get("attributeValue1");}
    get attributeKey2() {return this.createVariantForm.get("attributeKey2");}
    get attributeValue2() {return this.createVariantForm.get("attributeValue2");}
    get attributeKey3() {return this.createVariantForm.get("attributeKey3");}
    get attributeValue3() {return this.createVariantForm.get("attributeValue3");}

    ngOnInit() {
        this.productService.loadProducts();
        // const category = this.categoryService.getProductCategoryById(9);

    }

    onSubmitVariantForCreation() {
        if (this.createVariantForm.invalid) return;

        const formValue = this.createVariantForm.value;
        const productId = Number(formValue.productId); // parse to number if it's from input

        // // const attributes = new Map<string, string>(formValue.attributeKey1, formValue.attributeValue1)
        // // const attributes:{[key: string] : string;} = (formValue.attributeKey1, formValue.attributeValue1);
        // const attributes = new Map<string, string[]>();
        // attributes.set(<string>formValue.attributeKey1, [<string>formValue.attributeValue1]);
        // // attributes.set(<string>formValue.attributeKey2, [<string>formValue.attributeValue2]);
        // // attributes.set(<string>formValue.attributeKey3, [<string>formValue.attributeValue3]);

        if (
            !formValue.attributeKey1 || !formValue.attributeValue1 ||
            !formValue.attributeKey2 || !formValue.attributeValue2 ||
            !formValue.attributeKey3 || !formValue.attributeValue3
        ) {
            this.error.set('All attribute keys and values must be filled.');
            return;
        }

        // Convert to plain object for serialization
        const attributes: { [key: string]: string[] } = {
            [formValue.attributeKey1]: [formValue.attributeValue1],
            [formValue.attributeKey2]: [formValue.attributeValue2],
            [formValue.attributeKey3]: [formValue.attributeValue3]
        };

        const variant: Variant = {
            sku: formValue.sku!,
            price: Number(formValue.price),
            currency: formValue.currency!,
            stock: Number(formValue.stock),
            productId: productId,
            attributes: attributes

        };

        this.variantService.createVariant(variant).subscribe({
            next: (createdVariant) => {
                console.log('Variant created:', createdVariant);
                this.router.navigate(['/adminpanel']);
            },
            error: (err) => console.error('Failed to create variant:', err)
        });

        this.createVariantForm.reset();

    }

    goBack(){
        this.location.back();
    }
}
