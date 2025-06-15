import { Component, OnInit } from '@angular/core';
import { GiftcardService } from '../../services/giftcard.service';
import { Giftcard } from '../../models/giftcard';
import { GiftcardRedemptionRequest } from '../../models/giftcardRedemption';

@Component({
  selector: 'app-giftcard',
  template: `  `
})
export class GiftcardComponent implements OnInit {
  constructor(private giftcardService: GiftcardService) {}

  ngOnInit() {
    this.giftcardService.getAllGiftcards().subscribe(
      giftcards => console.log('Giftcards:', giftcards),
      error => console.error('Error:', error)
    );
  }

  redeemGiftcard(code: string, userId: number) {
    const redemptionRequest: GiftcardRedemptionRequest = {
      code,
      userId
    };

    this.giftcardService.redeemGiftcard(redemptionRequest).subscribe(
      response => {
        console.log('Redemption successful:', response);
        console.log('Remaining balance:', response.remainingBalance);
      },
      error => console.error('Redemption failed:', error)
    );
  }

  validateGiftcard(code: string, amount: number) {
    this.giftcardService.validateGiftcard(code).subscribe(
      isValid => console.log('Giftcard is valid:', isValid),
      error => console.error('Validation error:', error)
    );
  }
}