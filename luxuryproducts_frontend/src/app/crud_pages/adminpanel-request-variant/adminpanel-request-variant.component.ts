import {Component, inject} from '@angular/core';
import {FormControl, FormGroup, FormsModule, ReactiveFormsModule, Validators} from "@angular/forms";
import {Router, RouterLink} from "@angular/router";
import {VariantService} from "../../services/variant.service";
import {Location} from "@angular/common";

@Component({
  selector: 'app-adminpanel-request-variant',
    imports: [
        FormsModule,
        ReactiveFormsModule
    ],
  templateUrl: './adminpanel-request-variant.component.html',
  styleUrl: './adminpanel-request-variant.component.scss'
})
export class AdminpanelRequestVariantComponent {

    private variantService = inject(VariantService);
    private router = inject(Router);

    public variantIdForExport!: number;

    constructor(private location: Location){

    }

    protected requestVariantForUpdateForm = new FormGroup({
        "variantId": new FormControl("", [Validators.required, Validators.minLength(1)]),

    });
    get variantId() {return this.requestVariantForUpdateForm.get("variantId");}

    onSubmitVariantIdForRequest() {
        if (this.requestVariantForUpdateForm.invalid) return;

        const formValue = this.requestVariantForUpdateForm.value;

        const variantIdDefined = Number(formValue.variantId);

        this.variantIdForExport = variantIdDefined;

        this.variantService.updateVariantIdForUpdating(variantIdDefined);

        console.log(this.variantIdForExport);

        this.requestVariantForUpdateForm.reset(); // toevoegen als aparte resetknop?

        this.router.navigate(['/update-variant']);
    }

    goBack(){
        this.location.back();
    }

}
