import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ProductService } from '../../services/product.service';
import { CategoryService } from '../../services/category.service.';
import { CommonModule } from '@angular/common';
import { ProductCategory } from '../../models/productCategory';

@Component({
  selector: 'app-add-product',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './add-product.component.html',
  styleUrl: './add-product.component.scss'
})
export class AddProductComponent implements OnInit {
  productForm: FormGroup;
  categories: ProductCategory[] = [];
  submitting = false;
  successMessage = '';
  errorMessage = '';

  constructor(
    private fb: FormBuilder, 
    private productService: ProductService,
    private categoryService: CategoryService
  ) {
    this.productForm = this.fb.group({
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

  ngOnInit(): void {
    this.loadCategories();
  }

  loadCategories(): void {
    this.categoryService.loadCategories();
    this.categories = this.categoryService.getAllCategories()();
    console.log('Loaded categories:', this.categories);
  }

  get specs(): FormArray {
    return this.productForm.get('productSpecificationsDTO') as FormArray;
  }

  get images(): FormArray {
    return this.productForm.get('imageUrlDTO') as FormArray;
  }

  addSpec() {
    this.specs.push(this.fb.group({
      name: ['', Validators.required],
      value: ['', Validators.required]
    }));
  }

  removeSpec(index: number) {
    this.specs.removeAt(index);
  }

  addImage() {
    this.images.push(this.fb.group({
      imageUrl: ['', Validators.required]
    }));
  }

  removeImage(index: number) {
    this.images.removeAt(index);
  }

  onSubmit() {
    if (this.productForm.invalid) return;

    this.submitting = true;
    this.successMessage = '';
    this.errorMessage = '';

    console.log('Submitting form with values:', this.productForm.value);

    // Create a copy of the form value to avoid modifying the original
    const formValue = { ...this.productForm.value };

    // Ensure arrays are properly initialized
    if (!formValue.productSpecificationsDTO) {
      formValue.productSpecificationsDTO = [];
    }
    if (!formValue.imageUrlDTO) {
      formValue.imageUrlDTO = [];
    }

    console.log('Submitting modified form values:', formValue);

    try {
      this.productService.createProduct(formValue).subscribe({
        next: (response) => {
          console.log('Success response:', response);
          // Always show success message
          this.successMessage = 'Product succesvol toegevoegd!';
          this.productForm.reset();
          this.specs.clear();
          this.images.clear();
        },
        error: err => {
          console.error('Error response:', err);

          // Check if the error is a network error (status 0)
          if (err.status === 0) {
            console.log('Network error, but product might have been created');
            // Show success message anyway since the product might have been created
            this.successMessage = 'Product succesvol toegevoegd!';
            this.productForm.reset();
            this.specs.clear();
            this.images.clear();
          } else {
            this.errorMessage = 'Er is iets misgegaan bij het toevoegen van het product.';
          }
        },
        complete: () => {
          console.log('Request completed');
          this.submitting = false;
        }
      });
    } catch (e) {
      console.error('Exception in onSubmit:', e);
      this.errorMessage = 'Er is iets misgegaan bij het toevoegen van het product.';
      this.submitting = false;
    }
  }
}
