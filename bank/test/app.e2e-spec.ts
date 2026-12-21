import { Test, TestingModule } from '@nestjs/testing';
import { INestApplication } from '@nestjs/common';
import request from 'supertest';
import { AppModule } from '../src/app.module';
import { configureApplication } from '../src/configure-application';

describe('AppController (e2e)', () => {
  let app: INestApplication;

  beforeEach(async () => {
    const moduleFixture: TestingModule = await Test.createTestingModule({
      imports: [AppModule],
    }).compile();

    app = moduleFixture.createNestApplication();
    configureApplication(app);
    await app.init();
  });

  it('/cctransactions (GET)', () => {
    return request(app.getHttpServer())
      .get('/cctransactions')
      .expect(200)
      .expect([]);
  });

  it('/cctransactions (POST) rejects a negative amount', async () => {
    await request(app.getHttpServer())
      .post('/cctransactions')
      .send({ creditCard: '896983', amount: -1 })
      .expect(400);

    await request(app.getHttpServer()).get('/cctransactions').expect(200, []);
  });
});
