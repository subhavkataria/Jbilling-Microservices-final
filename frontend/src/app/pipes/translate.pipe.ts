import { Pipe, PipeTransform } from '@angular/core';
import { Observable } from 'rxjs';
import { TranslationService } from '../services/translation.service';

@Pipe({
  name: 'translate',
  pure: false
})
export class TranslatePipe implements PipeTransform {
  constructor(private translationService: TranslationService) {}

  transform(foreignId: number, tableId: number = 1, column: string = 'description'): Observable<string> {
    return this.translationService.getTranslation(tableId, foreignId, column);
  }
}
