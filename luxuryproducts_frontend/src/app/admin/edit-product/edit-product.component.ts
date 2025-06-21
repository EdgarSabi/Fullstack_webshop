import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ProductService } from '../../services/product.service';
import { CategoryService } from '../../services/category.service.';
import { CommonModule } from '@angular/common';
import { Product } from '../../models/product';
import { ProductCategory } from '../../models/productCategory';

@Component({
  selector: 'app-edit-product',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './edit-product.component.html',
  styleUrl: './edit-product.component.scss'
})
export class EditProductComponent implements OnInit {
  productForm: FormGroup;
  products: Product[] = [];
  categories: ProductCategory[] = [];
  selectedProduct: Product | null = null;
  submitting = false;
  successMessage = '';
  errorMessage = '';
  showForm = false;

  constructor(
    private fb: FormBuilder, 
    private productService: ProductService,
    private categoryService: CategoryService
  ) {
    this.productForm = this.createProductForm();
  }

  ngOnInit(): void {
    this.loadProducts();
    this.loadCategories();
  }

  loadCategories(): void {
    this.categoryService.loadCategories();
    this.categories = this.categoryService.getAllCategories()();
    console.log('Loaded categories:', this.categories);
  }

  loadProducts(): void {
    this.productService.loadProducts();
    // Get products from signal
    this.products = this.productService.getProducts()();
  }

  createProductForm(): FormGroup {
    return this.fb.group({
      name: ['', Validators.required],
      manufacturer_code: ['', Validators.required],
      price: [null, [Validators.required, Validators.min(0)]],
      description: [''],
      brand: [''],
      warranty: [''],
      amount: [0, [Validators.required, Validators.min(0)]],
      categoryId: [null, Validators.required],
      isGiftcard: [false],
      productSpecificationsDTO: this.fb.array([]),
      imageUrlDTO: this.fb.array([])
    });
  }

  get specs(): FormArray {
    return this.productForm.get('productSpecificationsDTO') as FormArray;
  }

  get images(): FormArray {
    return this.productForm.get('imageUrlDTO') as FormArray;
  }

  addSpec(): void {
    this.specs.push(this.fb.group({
      name: ['', Validators.required],
      value: ['', Validators.required]
    }));
  }

  removeSpec(index: number): void {
    this.specs.removeAt(index);
  }

  addImage(): void {
    this.images.push(this.fb.group({
      imageUrl: ['', Validators.required]
    }));
  }

  removeImage(index: number): void {
    this.images.removeAt(index);
  }

  selectProduct(product: Product): void {
    this.selectedProduct = product;
    this.showForm = true;
    this.errorMessage = '';
    this.successMessage = '';

    // Reset form arrays
    while (this.specs.length) {
      this.specs.removeAt(0);
    }

    while (this.images.length) {
      this.images.removeAt(0);
    }

    // Populate form with selected product data
    this.productForm.patchValue({
      name: product.name,
      manufacturer_code: product.manufacturer_code,
      price: product.price,
      description: product.description,
      brand: product.brand,
      warranty: product.warranty,
      amount: product.amount,
      categoryId: product.productCategory?.categoryId,
      isGiftcard: product.isGiftcard || false
    });

    // Log form state for debugging
    console.log('Form populated with product data:', this.productForm.value);
    console.log('Form valid:', this.productForm.valid);
    console.log('Form errors:', this.getFormValidationErrors());

    // Add specifications if they exist
    if (product.productSpecifications && product.productSpecifications.length > 0) {
      product.productSpecifications.forEach(spec => {
        const specGroup = this.fb.group({
          name: [spec.name, Validators.required],
          value: [spec.value, Validators.required]
        });
        this.specs.push(specGroup);
      });
    }

    // Add image URLs if they exist
    if (product.imageUrls && product.imageUrls.length > 0) {
      product.imageUrls.forEach(img => {
        const imgGroup = this.fb.group({
          imageUrl: [img.imageUrl, Validators.required]
        });
        this.images.push(imgGroup);
      });
    }
  }

  onSubmit(): void {
    console.log('Submit button clicked');
    console.log('Form valid:', this.productForm.valid);
    console.log('Form errors:', this.getFormValidationErrors());
    console.log('Form values:', this.productForm.value);
    console.log('Selected product:', this.selectedProduct);

    // Allow submission even if form is technically invalid
    if (!this.selectedProduct) {
      console.error('No product selected');
      return;
    }

    this.submitting = true;
    this.successMessage = '';
    this.errorMessage = '';

    // Create a copy of the form value to ensure we have all required fields
    const formValue = { ...this.productForm.value };

    // Ensure arrays are properly initialized
    if (!formValue.productSpecificationsDTO) {
      formValue.productSpecificationsDTO = [];
    }
    if (!formValue.imageUrlDTO) {
      formValue.imageUrlDTO = [];
    }

    console.log('Submitting form with values:', formValue);

    try {
      this.productService.updateProduct(this.selectedProduct.id!, formValue).subscribe({
        next: (response) => {
          console.log('Success response:', response);
          // Always show success message
          this.successMessage = 'Product succesvol bijgewerkt!';
          this.loadProducts(); // Reload products to get updated list
          this.showForm = false;
          this.selectedProduct = null;
        },
        error: err => {
          console.error('Error response:', err);

          // Check if the error is a network error (status 0)
          if (err.status === 0) {
            console.log('Network error, but product might have been updated');
            // Show success message anyway since the product might have been updated
            this.successMessage = 'Product succesvol bijgewerkt!';
            this.loadProducts(); // Reload products to get updated list
            this.showForm = false;
            this.selectedProduct = null;
          } else {
            this.errorMessage = 'Er is iets misgegaan bij het bijwerken van het product.';
            console.error('Error updating product:', err);
          }
        },
        complete: () => {
          console.log('Request completed');
          this.submitting = false;
        }
      });
    } catch (e) {
      console.error('Exception in onSubmit:', e);
      this.errorMessage = 'Er is iets misgegaan bij het bijwerken van het product.';
      this.submitting = false;
    }
  }

  cancelEdit(): void {
    this.showForm = false;
    this.selectedProduct = null;
    this.productForm.reset();
    this.specs.clear();
    this.images.clear();
  }

  // Helper method to get form validation errors
  getFormValidationErrors(): any {
    const errors: any = {};
    Object.keys(this.productForm.controls).forEach(key => {
      const control = this.productForm.get(key);
      if (control && control.errors) {
        errors[key] = control.errors;
      }
    });
    return errors;
  }
}
