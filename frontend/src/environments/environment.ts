// https://docs.digitalocean.com/products/spaces/reference/s3-sdk-examples/
// https://www.positronx.io/angular-video-player-using-ngx-videogular-with-customized-controls-example/
import { S3 } from "@aws-sdk/client-s3";

// This file can be replaced during build by using the `fileReplacements` array.
// `ng build --prod` replaces `environment.ts` with `environment.prod.ts`.
// The list of file replacements can be found in `angular.json`.

export const environment = {
  production: false,
  apiUrl: 'https://sistemaged-prod-sozea.ondigitalocean.app/resources/api',
  s3Name: 'dev'
};

export const s3Client = new S3({
  forcePathStyle: false, // Configures to use subdomain/virtual calling format.
  endpoint: "https://nyc3.digitaloceanspaces.com/ged/" + environment.s3Name,
  region: "us-east-1",
  credentials: {
    accessKeyId: 'CNQDCRSBVOW75UEAN5OY',
    secretAccessKey: 'DP1f0xk4VJ/bpG7E7ioqVJsm/g9LJ7SdezIGoyPhASw'
  }
});

/*
 * For easier debugging in development mode, you can import the following file
 * to ignore zone related error stack frames such as `zone.run`, `zoneDelegate.invokeTask`.
 *
 * This import should be commented out in production mode because it will have a negative impact
 * on performance if an error is thrown.
 */
// import 'zone.js/plugins/zone-error';  // Included with Angular CLI.
