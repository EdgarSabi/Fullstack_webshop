import {Component, inject, Input, OnInit, signal} from '@angular/core';
import {FormControl, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {Location} from "@angular/common";
import {ActivatedRoute, Router} from "@angular/router";
import {Product} from "../../models/product";
import {VariantService} from "../../services/variant.service";
import {ProductService} from "../../services/product.service";
import {Variant} from "../../models/variant";

@Component({
  selector: 'app-adminpanel-update-variant',
    imports: [
        ReactiveFormsModule
    ],
  templateUrl: './adminpanel-update-variant.component.html',
  styleUrl: './adminpanel-update-variant.component.scss'
})
export class AdminpanelUpdateVariantComponent implements OnInit{

    @Input({required: true}) product!: Product;
    private router = inject(Router);
    private variantService = inject(VariantService);
    private productService = inject(ProductService);

    protected products = this.productService.getProducts();

    error = signal('');

    productId2 = signal<number | null>(null);
    private route = inject(ActivatedRoute);

    variantId2 = signal<number | null>(null);
    protected variant = this.variantService.getVariant();

    private variantIdImport!: number;

    constructor(private location: Location){

    }

    ngOnInit() {
        console.log("this is the variantId that has arrived: " + this.variantService.getCurrentVariantIdForUpdating());
        this.variantIdImport = this.variantService.getCurrentVariantIdForUpdating();
        console.log(this.variantIdImport);

        if (this.variantIdImport) {
            this.variantService.getVariantById(this.variantIdImport).subscribe(variant => {

                console.log(variant);

                if (variant) {

                    const attributeKeys: string[] = [];
                    const attributeValues: string[] = [];

                    const attributeMap = new Map<string, string[]>(
                        Object.entries(variant.attributes).map(([key, value]) => {
                            if (Array.isArray(value)) {
                                return [key, value];
                            } else if (typeof value === 'string') {
                                return [key, [value]];
                            } else {
                                return [key, []];
                            }
                        })
                    );

                    attributeMap.forEach((valueArray, key) => {
                        attributeKeys.push(key);

                        if (Array.isArray(valueArray)) {
                            attributeValues.push(valueArray.join(', '));
                        } else if (typeof valueArray === 'string') {
                            // fallback for single string value (maybe user just entered a string)
                            attributeValues.push(valueArray);
                        } else {
                            attributeValues.push(''); // fallback if null or unexpected
                        }
                    });

                    console.log(attributeKeys[0]);
                    console.log(attributeKeys[1]);
                    console.log(attributeKeys[2]);

                    console.log(attributeValues[0])
                    console.log(attributeValues[1])
                    console.log(attributeValues[2])

                    this.updateVariantForm.patchValue({
                        variantId: String(variant.variantId),
                        sku: variant.sku,
                        price: String(variant.price),
                        currency: variant.currency,
                        stock: String(variant.stock),
                        productId: String(variant.productId),
                        attributeKey1: attributeKeys[0],
                        attributeValue1: attributeValues[0],
                        attributeKey2: attributeKeys[1],
                        attributeValue2: attributeValues[1],
                        attributeKey3: attributeKeys[2],
                        attributeValue3: attributeValues[2],
                    });
                } else {
                    this.error.set("Pariant not found.");
                }
            });
        } else {
            this.error.set("No variantId provided.");
        }

        this.route.paramMap.subscribe((params) => {
            const productIdStr = params.get('productId');
            const variantId = params.get('variantId');

            if (variantId) {
                this.variantId2.set(+variantId);
                this.variantService.loadVariantById(+variantId);
            }

            if (productIdStr) {
                const productId = +productIdStr;
                this.productId2.set(productId);
            }
        });
    }

    protected updateVariantForm = new FormGroup({
        "variantId": new FormControl("",[Validators.required, Validators.minLength(1)]),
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
    get variantId() {return this.updateVariantForm.get("variantId");}
    get sku() {return this.updateVariantForm.get("sku");}
    get price() {return this.updateVariantForm.get("price");}
    get currency() {return this.updateVariantForm.get("currency");}
    get stock() {return this.updateVariantForm.get("stock");}
    get productId() {return this.updateVariantForm.get("productId");}
    get attributeKey1() {return this.updateVariantForm.get("attributeKey1");}
    get attributeValue1() {return this.updateVariantForm.get("attributeValue1");}
    get attributeKey2() {return this.updateVariantForm.get("attributeKey2");}
    get attributeValue2() {return this.updateVariantForm.get("attributeValue2");}
    get attributeKey3() {return this.updateVariantForm.get("attributeKey3");}
    get attributeValue3() {return this.updateVariantForm.get("attributeValue3");}

    onSubmitVariantForUpdating() {
        console.log(this.sku);
        if (this.updateVariantForm.invalid) return;

        const formValue = this.updateVariantForm.value;

        const variantIdDefined = Number(formValue.variantId);
        console.log(variantIdDefined);
        const productIdDefined = Number(formValue.productId);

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
            variantId: variantIdDefined,
            sku: formValue.sku!,
            price: Number(formValue.price),
            currency: formValue.currency!,
            stock: Number(formValue.stock),
            productId: productIdDefined,
            attributes: attributes
        };

        console.log(variant.sku);

        console.log(variant.attributes);

        this.variantService.updateVariantById(variantIdDefined, variant).subscribe({
            next: (updatedVariant) => {
                console.log('Variant updated:', updatedVariant);
                this.router.navigate(['/adminpanel']);
            },
            error: (err) => console.error('Failed to update variant:', err)
        });
    }

    goBack(){
        this.location.back();
    }
}
