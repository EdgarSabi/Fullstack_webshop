import { inject, Injectable, signal } from "@angular/core";
import { Product } from "../models/product";
import { HttpClient } from "@angular/common/http";
import { environment } from "../../environments/environment";
import { Observable, tap, catchError } from "rxjs";

@Injectable({
  providedIn: "root",
})
export class ProductService {
  private products = signal<Product[]>([]);
  private httpClient = inject(HttpClient);
  private product = signal<Product | null>(null);
  private apiUrl = environment.apiUrl;

  private productUrl = `${this.apiUrl}/products`;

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
        error: (err) => console.error("Error loading product:", err),
      });
  }

  public loadProducts() {
    this.httpClient.get<Product[]>(environment.apiUrl + "/products").subscribe({
      next: (responseData) => {
        this.products.set(responseData);
      },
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
    const productUrl = `${this.productUrl}/create`;

    const productToSend = {
      name: product.name,
      manufacturer_code: product.manufacturer_code,
      price: product.price,
      description: product.description,
      brand: product.brand,
      warranty: product.warranty,
      amount: product.amount,
      categoryId: product.categoryId,
      isGiftcard: product.isGiftcard,
      productSpecificationsDTO:
        Array.isArray(product.productSpecificationsDTO) &&
        product.productSpecificationsDTO.length > 0
          ? product.productSpecificationsDTO
          : null,
      imageUrlDTO:
        Array.isArray(product.imageUrlDTO) && product.imageUrlDTO.length > 0
          ? product.imageUrlDTO
          : null,
    };

    return new Observable((observer) => {
      this.httpClient
        .post<any>(productUrl, productToSend, {
          observe: "response",
          headers: { "Content-Type": "application/json" },
        })
        .subscribe({
          next: (response) => {
            observer.next(response.body);
            observer.complete();
          },
          error: (error) => {
            console.error("ProductService: Message", error.message);
          },
        });
    });
  }

  public updateProduct(id: number, product: Product): Observable<any> {
    const productUrl = `${this.productUrl}/${id}`;
    const productToSend = {
      name: product.name,
      manufacturer_code: product.manufacturer_code,
      price: product.price,
      description: product.description,
      brand: product.brand,
      warranty: product.warranty,
      amount: product.amount,
      categoryId: product.categoryId,
      isGiftcard: product.isGiftcard,
      productSpecificationsDTO:
        Array.isArray(product.productSpecificationsDTO) &&
        product.productSpecificationsDTO.length > 0
          ? product.productSpecificationsDTO
          : null,
      imageUrlDTO:
        Array.isArray(product.imageUrlDTO) && product.imageUrlDTO.length > 0
          ? product.imageUrlDTO
          : null,
    };

    return new Observable((observer) => {
      this.httpClient
        .put<any>(productUrl, productToSend, {
          observe: "response",
          headers: { "Content-Type": "application/json" },
        })
        .subscribe({
          next: (response) => {
            observer.next(response.body);
            observer.complete();
          },
          error: (error) => {
            console.error("ProductService: Message", error.message);
          },
        });
    });
  }

  public deleteProduct(id: number): Observable<any> {
    const productUrl = `${this.productUrl}/${id}`;

    return new Observable((observer) => {
      this.httpClient
        .delete<any>(productUrl, {
          observe: "response",
          headers: { "Content-Type": "application/json" },
        })
        .subscribe({
          next: (response) => {
            observer.next(response.body);
            observer.complete();
          },
          error: (error) => {
            console.error("ProductService: Error response", error);
          },
        });
    });
  }


}
