import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterModule, Router, NavigationEnd, ActivatedRoute } from '@angular/router';
import { filter } from 'rxjs/operators';

@Component({
  selector: 'app-admin',
  imports: [RouterModule, CommonModule],
  templateUrl: './admin.component.html',
  styleUrl: './admin.component.scss'
})
export class AdminComponent implements OnInit {
  currentAction: string = '';
  showInstructions: boolean = true;

  constructor(private router: Router, private activatedRoute: ActivatedRoute) {}

  ngOnInit() {
    // Listen for route changes to update the current action
    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd)
    ).subscribe(() => {
      this.updateCurrentAction();
    });

    // Check the initial route
    this.updateCurrentAction();
  }

  private updateCurrentAction() {
    const url = this.router.url;

    if (url.includes('/add-product')) {
      this.currentAction = 'Product toevoegen';
      this.showInstructions = false;
      console.log('Action selected: Product toevoegen');
    } else if (url.includes('/edit-product')) {
      this.currentAction = 'Product bewerken';
      this.showInstructions = false;
      console.log('Action selected: Product bewerken');
    } else if (url.includes('/remove-product')) {
      this.currentAction = 'Product verwijderen';
      this.showInstructions = false;
      console.log('Action selected: Product verwijderen');
    } else {
      this.currentAction = '';
      this.showInstructions = true;
      console.log('No action selected');
    }
  }
}
