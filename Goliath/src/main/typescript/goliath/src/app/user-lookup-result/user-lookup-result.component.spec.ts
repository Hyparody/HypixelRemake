import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UserLookupResultComponent } from './user-lookup-result.component';

describe('UserLookupResultComponent', () => {
  let component: UserLookupResultComponent;
  let fixture: ComponentFixture<UserLookupResultComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ UserLookupResultComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UserLookupResultComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
