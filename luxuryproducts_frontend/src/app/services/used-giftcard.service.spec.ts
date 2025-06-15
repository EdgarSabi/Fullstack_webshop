import { TestBed } from '@angular/core/testing';

import { UsedGiftcardService } from './used-giftcard.service';

describe('UsedGiftcardService', () => {
  let service: UsedGiftcardService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(UsedGiftcardService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
