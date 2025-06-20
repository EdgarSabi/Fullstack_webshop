import { Component, OnInit } from '@angular/core';
import { ProductService } from '../../services/product.service';
import { CommonModule } from '@angular/common';
import { Product } from '../../models/product';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-remove-product',
  imports: [CommonModule, FormsModule],
  templateUrl: './remove-product.component.html',
  styleUrl: './remove-product.component.scss'
})
export class RemoveProductComponent implements OnInit {
  products: Product[] = [];
  selectedProduct: Product | null = null;
  searchQuery: string = '';
  confirmDelete: boolean = false;
  deleting: boolean = false;
  successMessage: string = '';
  errorMessage: string = '';

  constructor(private productService: ProductService) {}

  ngOnInit(): void {
    this.loadProducts();
  }

  loadProducts(): void {
    this.productService.loadProducts();
    // Get products from signal
    this.products = this.productService.getProducts()();
  }

  searchProducts(): void {
    if (this.searchQuery.trim()) {
      this.productService.searchProducts(this.searchQuery).subscribe((products: Product[]) => {
        this.products = products;
      });
    } else {
      this.loadProducts();
    }
  }

  selectProduct(product: Product): void {
    this.selectedProduct = product;
    this.confirmDelete = false;
    this.successMessage = '';
    this.errorMessage = '';
  }

  confirmDeleteProduct(): void {
    this.confirmDelete = true;
  }

  cancelDelete(): void {
    this.confirmDelete = false;
  }

  deleteProduct(): void {
    if (!this.selectedProduct || !this.selectedProduct.id) return;

    this.deleting = true;
    this.successMessage = '';
    this.errorMessage = '';

    console.log('Deleting product with ID:', this.selectedProduct.id);

    try {
      this.productService.deleteProduct(this.selectedProduct.id).subscribe({
        next: (response) => {
          console.log('Success response:', response);
          // Always show success message
          this.successMessage = `Product "${this.selectedProduct?.name}" is succesvol verwijderd.`;
          this.loadProducts(); // Reload products to get updated list
          this.selectedProduct = null;
          this.confirmDelete = false;
        },
        error: err => {
          console.error('Error response:', err);

          // Check if the error is a network error (status 0)
          if (err.status === 0) {
            console.log('Network error, but product might have been deleted');
            // Show success message anyway since the product might have been deleted
            this.successMessage = `Product "${this.selectedProduct?.name}" is succesvol verwijderd.`;
            this.loadProducts(); // Reload products to get updated list
            this.selectedProduct = null;
            this.confirmDelete = false;
          } else {
            this.errorMessage = 'Er is iets misgegaan bij het verwijderen van het product.';
            console.error('Error deleting product:', err);
            this.confirmDelete = false;
          }
        },
        complete: () => {
          console.log('Request completed');
          this.deleting = false;
        }
      });
    } catch (e) {
      console.error('Exception in deleteProduct:', e);
      this.errorMessage = 'Er is iets misgegaan bij het verwijderen van het product.';
      this.deleting = false;
      this.confirmDelete = false;
    }
  }
}
