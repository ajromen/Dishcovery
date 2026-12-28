import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';

export interface Place {
  name: string;
  country: string;
  type: string; // 'country' ili 'state' (region) - provera da ne bi bilo italy, italy npr
  extent?: [number, number, number, number]; // zapad, sever, istok, jug - granice
}

interface PhotonResponse { //u sustini deo photon odgovora
  features: { properties: Place }[];
}

@Injectable({ providedIn: 'root' })
export class PlaceSearchApi {
    private readonly http = inject(HttpClient);

    search(query: string): Observable<Place[]> {
        return this.http.get<PhotonResponse>('https://photon.komoot.io/api/', {
            params: {q: query, lang: 'en', limit: 6, layer: ['country', 'state'] }, //najvise 6 predloga, layer vrati samo gradove i regione
        }).pipe(map((res) => res.features.map((f) => f.properties))); //res je PhotonResponse iz kog se uzima features i za svaki njegov el
                                                                      //se radi sledece: uzme se samo properties a to je Place
    }

}
