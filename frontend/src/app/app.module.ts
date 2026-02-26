import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from '@angular/common/http';
import { RouterModule, Routes } from '@angular/router';
import { FormsModule } from '@angular/forms';

import { AppComponent } from './app.component';
import { ProductListComponent } from './product/product-list.component';
import { ProductShowComponent } from './product/product-show.component';
import { ProductCategoryAddComponent } from './product/product-category-add.component';
import { CustomerListComponent } from './customer/customer-list.component';
import { CustomerShowComponent } from './customer/customer-show.component';
import { NavigationComponent } from './components/navigation/navigation.component';
import { TranslatePipe } from './pipes/translate.pipe';
import { TranslationService } from './services/translation.service';
import { NavigationService } from './services/navigation.service';

const routes: Routes = [
  { path: 'customers', component: CustomerListComponent },
  { path: 'customers/:id', component: CustomerShowComponent },
  { path: 'product/show/:id', component: ProductShowComponent },
  { path: 'product/category/add', component: ProductCategoryAddComponent },
  { path: 'products', component: ProductListComponent },
  { path: '', redirectTo: '/customers', pathMatch: 'full' }
];

@NgModule({
  declarations: [
    AppComponent,
    ProductListComponent,
    ProductShowComponent,
    ProductCategoryAddComponent,
    CustomerListComponent,
    CustomerShowComponent,
    NavigationComponent,
    TranslatePipe
  ],
  imports: [
    BrowserModule,
    HttpClientModule,
    FormsModule,
    RouterModule.forRoot(routes)
  ],
  providers: [TranslationService, NavigationService],
  bootstrap: [AppComponent]
})
export class AppModule { }
