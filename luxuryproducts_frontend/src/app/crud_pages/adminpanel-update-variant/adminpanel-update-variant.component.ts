import {Component, inject, Input, OnInit, signal} from '@angular/core';
import {FormControl, FormGroup, ReactiveFormsModule, Validators} from "@angular/forms";
import {Location} from "@angular/common";
import {ActivatedRoute, Router, RouterLink} from "@angular/router";
import {Product} from "../../models/product";
import {VariantService} from "../../services/variant.service";
import {ProductService} from "../../services/product.service";
import {CustomUserService} from "../../services/customUser.service.";
import {CategoryService} from "../../services/category.service.";
import {Variant} from "../../models/variant";

@Component({
  selector: 'app-adminpanel-update-variant',
    imports: [
        ReactiveFormsModule
        // RouterLink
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
    // protected product = this.productService.getProduct();

    variantId2 = signal<number | null>(null);
    protected variant = this.variantService.getVariant();

    private variantIdImport!: number;

    private variantIdInput: number = 1;

    protected variantForPlaceholders?: Variant;

    constructor(private location: Location){

    }

    ngOnInit() {
        console.log("this is the variantId that has arrived: " + this.variantService.getCurrentVariantIdForUpdating());
        this.variantIdImport = this.variantService.getCurrentVariantIdForUpdating();
        console.log(this.variantIdImport);
        // this.productService.loadProducts();
        // this.variantService.loadVariants();

        if (this.variantIdImport) {
            this.variantService.getVariantById(this.variantIdImport).subscribe(variant => {

                console.log(variant);

                // const attributeKeyArray: MapIterator<string> = variant.attributes.keys();
                // console.log(attributeKeyArray);


                if (variant) {
                    // const attributeKeyArray: MapIterator<string> = variant.attributes.keys();
                    // console.log(attributeKeyArray);

                    // variant.attributes.forEach(value => {
                    //     console.log(value);
                    // });
                    // variant.attributes.forEach(key => {
                    //     console.log(key);
                    // });
                    // for (let key in variant.attributes.keys()) {
                    //     let value = variant.attributes.get(key);
                    //     console.log(key, value);
                    // }

                    const attributeKeys: string[] = [];
                    const attributeValues: string[] = [];

                    // const attributeMap = new Map<string, string[]>(
                    //     Object.entries(variant.attributes)
                    // );
                    //
                    // attributeMap.forEach((valueArray, key) => {
                    //     attributeKeys.push(key);
                    //     // Join the string[] into a comma-separated string, or just get the first value if that's your use case
                    //     attributeValues.push(valueArray.join(', ')); // or valueArray[0] if only one value matters
                    // });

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
                // console.log(variant.variantCategory?.categoryId);
                // console.log(variant.categoryId);
            });
        } else {
            this.error.set("No variantId provided.");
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
                this.variantId2.set(+variantId);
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
        // const categoryId = Number(formValue.categoryId); // parse to number if it's from input

        const variantIdDefined = Number(formValue.variantId);
        console.log(variantIdDefined);
        const productIdDefined = Number(formValue.productId);

        // const attributes = new Map<string, string[]>();
        // attributes.set(<string>formValue.attributeKey1, [<string>formValue.attributeValue1]);
        // attributes.set(<string>formValue.attributeKey2, [<string>formValue.attributeValue2]);
        // attributes.set(<string>formValue.attributeKey3, [<string>formValue.attributeValue3]);
        //
        // console.log(attributes);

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

        // this.updateProductForm.reset(); // toevoegen als aparte resetknop?
    }

    goBack(){
        this.location.back();
    }
}
