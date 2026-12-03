package Teletubs;
import robocode.*;
import java.awt.Color;

public class TinkyWinky extends AdvancedRobot
{
	int direcao = 1;
	double curva = 3;
	double energiaInimigo = 100;

	// define as cores e anda pela arena, desviando das paredes
	public void run() {
		setColors(new Color(128, 0, 128), new Color(160, 32, 240), new Color(200, 120, 255));
		setBulletColor(new Color(186, 85, 211));

		setAdjustGunForRobotTurn(true);
		setAdjustRadarForGunTurn(true);

		while (true) {
			if (pertoDaParede()) {
				setMaxVelocity(4);
				irParaCentro();
			} else {
				setMaxVelocity(8);
				setTurnRight(curva);
			}
			setAhead(100 * direcao);

			// MUDOU: só procura com o radar se ele não estiver seguindo um inimigo
			if (getRadarTurnRemaining() == 0) {
				setTurnRadarRight(360);
			}
			execute();
		}
	}

	// verifica se o robô está perto de alguma parede
	boolean pertoDaParede() {
		double margem = 100;
		return getX() < margem || getY() < margem
			|| getX() > getBattleFieldWidth() - margem
			|| getY() > getBattleFieldHeight() - margem;
	}

	// vira o robô para longe da parede, em direção ao centro
	void irParaCentro() {
		direcao = 1;
		double alvo;
		if (getX() < 100) {
			alvo = 90;
		} else if (getX() > getBattleFieldWidth() - 100) {
			alvo = 270;
		} else if (getY() < 100) {
			alvo = 0;
		} else {
			alvo = 180;
		}

		double giro = alvo - getHeading();
		if (giro > 180) {
			giro = giro - 360;
		}
		if (giro < -180) {
			giro = giro + 360;
		}
		setTurnRight(giro);
	}

	// quando vê um inimigo, desvia se ele atirou e mira nele
	public void onScannedRobot(ScannedRobotEvent e) {
		// MUDOU: radar vai e volta em cima do inimigo, para vê-lo a cada rodada
		setTurnRadarLeft(getRadarTurnRemaining());

		double queda = energiaInimigo - e.getEnergy();
		if (queda > 0 && queda <= 3) {
			direcao = -direcao;
			curva = -curva;
		}
		energiaInimigo = e.getEnergy();

		double giroCanhao = getHeading() + e.getBearing() - getGunHeading();
		if (giroCanhao > 180) {
			giroCanhao = giroCanhao - 360;
		}
		if (giroCanhao < -180) {
			giroCanhao = giroCanhao + 360;
		}
		setTurnGunRight(giroCanhao);

		// MUDOU: só atira se o canhão estiver bem apontado (antes: 10 graus)
		if (getGunHeat() == 0 && giroCanhao < 5 && giroCanhao > -5) {
			if (e.getDistance() < 200) {
				setFire(3);
			} else {
				setFire(1);
			}
		}
	}

	// quando leva um tiro, muda de direção
	public void onHitByBullet(HitByBulletEvent e) {
		direcao = -direcao;
	}

	// quando bate em outro robô, muda de direção
	public void onHitRobot(HitRobotEvent e) {
		direcao = -direcao;
	}
}