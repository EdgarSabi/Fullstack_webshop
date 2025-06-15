import { Component, OnInit } from '@angular/core';
import { GiftcardService } from '../../services/giftcard.service';
import { Giftcard } from '../../models/giftcard';
import { CustomUserService } from '../../services/customUser.service.';// Assuming you have this
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-my-giftcards',
  templateUrl: './my-giftcards.component.html',
  styleUrls: ['./my-giftcards.component.scss'],
  imports: [CommonModule]
})
export class MyGiftcardsComponent implements OnInit {
  purchasedGiftcards: Giftcard[] = [];
  usedGiftcards: Giftcard[] = [];
  isLoading = false;
  error: string | null = null;
  activeTab: 'purchased' | 'used' = 'purchased';

  constructor(
    private giftcardService: GiftcardService,
    private userService: CustomUserService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadGiftcards();
  }

  loadGiftcards(): void {
    this.isLoading = true;
    this.error = null;

    const currentUser = this.userService.getUserInfo()();
    
    if (!currentUser || !currentUser.userId) {
      this.error = 'No user found. Please log in.';
      this.isLoading = false;
      this.router.navigate(['/login']);
      return;
    }

    this.giftcardService.getAllUserGiftcards(currentUser.userId).subscribe({
      next: (response) => {
        this.purchasedGiftcards = response.purchased;
        this.usedGiftcards = response.using;
        this.isLoading = false;
      },
      error: (error) => {
        this.error = 'Failed to load giftcards. Please try again later.';
        this.isLoading = false;
        console.error('Error loading giftcards:', error);
      }
    });
  }


  switchTab(tab: 'purchased' | 'used'): void {
    this.activeTab = tab;
  }

  formatExpiryDate(date: string): string {
    return new Date(date).toLocaleDateString();
  }
}