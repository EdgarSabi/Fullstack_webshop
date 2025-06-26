import {inject, Injectable, signal} from "@angular/core";
import {HttpClient} from "@angular/common/http";
import {Product} from "../models/product";
import {environment} from "../../environments/environment";
import {Observable, tap} from "rxjs";
import {Variant} from "../models/variant";

@Injectable({
    providedIn: 'root'
})

export class VariantService {
    private variants = signal<Variant[]>([]);
    private httpClient=  inject(HttpClient);
    private variant = signal<Variant | null> (null)

    private _variantIdForUpdating = signal<number>(0);

    private _variantsEndpoint: string = environment.apiUrl + "/variants";

    constructor(private http: HttpClient) {
    }

    public getVariants(){
        return this.variants.asReadonly();
    }
    public getVariant() {
        return this.variant.asReadonly();
    }

    public getVariantById(id: number): Observable<Variant> {
        return this.http.get<Variant>(`${this._variantsEndpoint}/${id}`);
    }

    public getVariantByProductId(productId: number): Observable<Variant> {
        return this.http.get<Variant>(`${this._variantsEndpoint}/by/${productId}`);
    }

    public loadVariantById(id:number){
        this.httpClient.get<Variant>(environment.apiUrl + `/variants/${id}`).subscribe({
            next: (data) => this.variant.set(data),
            error: (err) => console.error('Error loading variant:', err)
        });
    }

    public loadVariants() {
        console.log("reloaded variants");
        this.httpClient.get<Variant[]>(
            environment.apiUrl +'/variants',
        ).subscribe({
                next: (responseData) => {
                    this.variants.set(responseData);
                }
            }
        )
    }

    public createVariant(variant: Variant): Observable<any> {
        return this.http.post<Variant>(this._variantsEndpoint + '/create', variant);
    }

    public updateVariantById(id: number, variant: Variant): Observable<Variant> {
        return this.http.put<Variant>(`${this._variantsEndpoint}/update/${id}`, variant);
    }

    public searchVariants(query:string) {
        this.httpClient.get<Variant[]>(environment.apiUrl + `/variants/search?query=${query}`).pipe(tap({
            next: (data) => this.variants.set(data),
            error: (err) => console.error('Error loading variants:', err)

        }))
    }

    public deleteVariantById(id: number): Observable<Variant> {
        return this.http.delete<Variant>(`${this._variantsEndpoint}/${id}`);
    }

    public deleteVariantsByProduct(product: Product): Observable<Variant> {
        console.log("function 3 works and sent product to backend")
        console.log(product);

        const productId = product.productId
        return this.http.delete<Variant>(`${this._variantsEndpoint}/by-product-id/${productId}`);
    }

    //variantId for updating a Variant
    updateVariantIdForUpdating(variantIdForUpdatingValue: number) {
        this._variantIdForUpdating.set(variantIdForUpdatingValue);
        console.log("This is the current variantId that's going to be updated: " + this._variantIdForUpdating);
    }

    getCurrentVariantIdForUpdating(): number {
        return this._variantIdForUpdating();
    }
}