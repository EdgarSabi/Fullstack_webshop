import {Component, inject} from '@angular/core';
import {FormControl, FormGroup, FormsModule, ReactiveFormsModule, Validators} from "@angular/forms";
import {Router, RouterLink} from "@angular/router";
import {ProductService} from "../../services/product.service";
import {Location} from "@angular/common";

@Component({
  selector: 'app-adminpanel-request-product',
    imports: [
        FormsModule,
        ReactiveFormsModule
    ],
  templateUrl: './adminpanel-request-product.component.html',
  styleUrl: './adminpanel-request-product.component.scss'
})
export class AdminpanelRequestProductComponent {

    private productService = inject(ProductService);
    private router = inject(Router);

    public productIdForExport!: number;

    constructor(private location: Location){

    }

    protected requestProductForUpdateForm = new FormGroup({
        "productId": new FormControl("", [Validators.required, Validators.minLength(1)]),

    });
    get productId() {return this.requestProductForUpdateForm.get("productId");}

    onSubmitProductIdForRequest() {
        if (this.requestProductForUpdateForm.invalid) return;

        const formValue = this.requestProductForUpdateForm.value;

        const productIdDefined = Number(formValue.productId);

        this.productIdForExport = productIdDefined;

        this.productService.updateProductIdForUpdating(productIdDefined);

        console.log(this.productIdForExport);

        this.requestProductForUpdateForm.reset(); // toevoegen als aparte resetknop?

        this.router.navigate(['/update-product']);
    }

    getProductIdForExport(): number {
        return this.productIdForExport;
    }

    goBack(){
        this.location.back();
    }
}
