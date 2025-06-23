import {Component, inject, signal} from '@angular/core';
import {FormControl, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {Router} from "@angular/router";
import {Product} from "../../models/product";
import {ProductService} from "../../services/product.service";
import {Location} from "@angular/common";

@Component({
  selector: 'app-adminpanel-create-product',
    imports: [
        ReactiveFormsModule
    ],
  templateUrl: './adminpanel-create-product.component.html',
  styleUrl: './adminpanel-create-product.component.scss'
})
export class AdminpanelCreateProductComponent {
    private router = inject(Router);
    private productService = inject(ProductService);
    error = signal('');

    constructor(private location: Location){

    }

    protected createProductForm = new FormGroup({
        "name": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "manufacturer_code": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "price": new FormControl("",[Validators.required, Validators.minLength(1)]),
        "description": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "brand": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "warranty": new FormControl("",[Validators.required, Validators.minLength(2)]),
        "amount": new FormControl("",[Validators.required, Validators.minLength(1)]),

    });
    get name() {return this.createProductForm.get("name");}
    get manufacturer_code() {return this.createProductForm.get("manufacturer_code");}
    get price() {return this.createProductForm.get("price");}
    get description() {return this.createProductForm.get("description");}
    get brand() {return this.createProductForm.get("brand");}
    get warranty() {return this.createProductForm.get("warranty");}
    get amount() {return this.createProductForm.get("amount");}

    onSubmitProductForCreation() {
        if (this.createProductForm.invalid) return;

        const formValue = this.createProductForm.value;

        const product: Product = {
            name: formValue.name!,
            manufacturer_code: formValue.manufacturer_code!,
            price: Number(formValue.price),
            description: formValue.description!,
            brand: formValue.brand!,
            warranty: formValue.warranty!,
            amount: Number(formValue.amount),
            isGiftcard: false
        };

        this.productService.createProduct(product).subscribe({
            next: (createdProduct) => {
                console.log('Product created:', createdProduct);
                this.router.navigate(['/adminpanel']);
            },
            error: (err) => console.error('Failed to create product:', err)
        });

        this.createProductForm.reset();

    }

    goBack(){
        this.location.back();
    }
}
