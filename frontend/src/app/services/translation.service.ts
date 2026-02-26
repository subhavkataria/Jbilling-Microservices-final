import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, map, shareReplay } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class TranslationService {
  private apiUrl = 'http://localhost:8086/api/v1/translations';
  private cache = new Map<string, Observable<string>>();
  private currentLanguageId = 1; // Default: English

  constructor(private http: HttpClient) {
    const savedLang = localStorage.getItem('languageId');
    if (savedLang) this.currentLanguageId = +savedLang;
  }

  setLanguage(languageId: number): void {
    this.currentLanguageId = languageId;
    localStorage.setItem('languageId', languageId.toString());
    this.cache.clear();
  }

  getLanguage(): number {
    return this.currentLanguageId;
  }

  getTranslation(tableId: number, foreignId: number, column: string, languageId?: number): Observable<string> {
    const lang = languageId || this.currentLanguageId;
    const cacheKey = `${tableId}-${foreignId}-${column}-${lang}`;
    
    if (!this.cache.has(cacheKey)) {
      this.cache.set(cacheKey, 
        this.http.get<{translation: string}>(`${this.apiUrl}?tableId=${tableId}&foreignId=${foreignId}&column=${column}&languageId=${lang}`)
          .pipe(
            map(response => response.translation || ''),
            catchError(() => of('')),
            shareReplay(1)
          )
      );
    }
    return this.cache.get(cacheKey)!;
  }

  getAllTranslations(tableId: number, foreignId: number, column: string): Observable<Map<number, string>> {
    return this.http.get<{[key: number]: string}>(`${this.apiUrl}/all?tableId=${tableId}&foreignId=${foreignId}&column=${column}`)
      .pipe(
        map(obj => new Map(Object.entries(obj).map(([k, v]) => [+k, v]))),
        catchError(() => of(new Map()))
      );
  }
}
