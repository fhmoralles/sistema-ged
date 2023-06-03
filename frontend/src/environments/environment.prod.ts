// https://docs.digitalocean.com/products/spaces/reference/s3-sdk-examples/
// https://www.positronx.io/angular-video-player-using-ngx-videogular-with-customized-controls-example/
import { S3 } from "@aws-sdk/client-s3";

export const environment = {
  production: true,
  apiUrl: 'https://sistemaged-prod-sozea.ondigitalocean.app/resources/api',
  mapsKey: '',
  s3Name: 'prod'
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
