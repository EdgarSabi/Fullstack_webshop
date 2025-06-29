import {Component, Input} from '@angular/core';
import {environment} from '../../../environments/environment';
import {ImageUrl} from '../../models/imageUrl';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-image-slider',
  imports: [CommonModule],
  templateUrl:'./image-slider.component.html',
  styleUrl: './image-slider.component.scss'
})
export class ImageSliderComponent {
  protected readonly environment = environment;
  @Input() images!: ImageUrl[];
  currentIndex = 0;

  nextImage() {
    if (this.images && this.images.length > 0) {
      this.currentIndex = (this.currentIndex + 1) % this.images.length;
    }
  }

  prevImage() {
    if (this.images && this.images.length > 0) {
      this.currentIndex = (this.currentIndex - 1 + this.images.length) % this.images.length;
    }
  }
}
