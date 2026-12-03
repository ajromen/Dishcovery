import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RecipeMap } from './recipe-map';

describe('RecipeMap', () => {
  let component: RecipeMap;
  let fixture: ComponentFixture<RecipeMap>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RecipeMap],
    }).compileComponents();

    fixture = TestBed.createComponent(RecipeMap);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
