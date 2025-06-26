import { inject, Injectable, signal } from "@angular/core";
import { Product } from "../models/product";
import { HttpClient } from "@angular/common/http";
import { environment } from "../../environments/environment";
import { Observable, tap } from "rxjs";

@Injectable({
  providedIn: "root",
})
export class ProductService {
  private products = signal<Product[]>([]);
  private httpClient = inject(HttpClient);
  private product = signal<Product | null>(null);
  private apiUrl = environment.apiUrl;

  private _productIdForUpdating = signal<number>(0);

  private _productsEndpoint: string = environment.apiUrl + "/products";

  constructor(private http: HttpClient) {
  }

  public getProducts() {
    return this.products.asReadonly();
  }
  public getProduct() {
    return this.product.asReadonly();
  }

  public loadProductById(id: number) {
    this.httpClient
      .get<Product>(environment.apiUrl + `/products/${id}`)
      .subscribe({
        next: (data) => this.product.set(data),
        error: (err) => console.error('Error loading product:', err)
      });
  }

  public getProductById(id: number): Observable<Product> {
    return this.http.get<Product>(`${this._productsEndpoint}/${id}`);
  }

  public loadProducts() {
    this.httpClient.get<Product[]>(
      environment.apiUrl +'/products',
    ).subscribe({
        next: (responseData) => {
          this.products.set(responseData);
        }
      });
  }

  public searchProducts(query: string): Observable<Product[]> {
    return this.httpClient
      .get<Product[]>(environment.apiUrl + `/products/search?query=${query}`)
      .pipe(
        tap({
          next: (data) => this.products.set(data),
          error: (err) => console.error("Error loading products:", err),
        })
      );
  }


    public createProduct(product: Product): Observable<any> {
        return this.http.post<Product>(this._productsEndpoint + '/create', product);
    }

    public updateProductById(id: number, product: Product): Observable<Product> {
        return this.http.put<Product>(`${this._productsEndpoint}/update/${id}`, product);
    }

    public deleteProductById(id: number): Observable<Product> {
        console.log("product with this id will be sent to the backend" + id);
        return this.http.delete<Product>(`${this._productsEndpoint}/${id}`);
    }

    updateProductIdForUpdating(productIdForUpdatingValue: number) {
        this._productIdForUpdating.set(productIdForUpdatingValue);
        console.log("This is the current productId that's going to be updated: " + this._productIdForUpdating);
    }

    getCurrentProductIdForUpdating(): number {
        return this._productIdForUpdating();
    }

}
