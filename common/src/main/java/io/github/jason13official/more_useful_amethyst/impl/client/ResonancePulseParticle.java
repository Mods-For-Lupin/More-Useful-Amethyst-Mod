package io.github.jason13official.more_useful_amethyst.impl.client;

import io.github.jason13official.more_useful_amethyst.impl.common.resonance.ResonanceEffects;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;

/// bright spark flies in a straight line for `ResonanceEffects.TRAVEL_TICKS`, leaving a purple dust trail
/// (we should have done this so much sooner)
public class ResonancePulseParticle extends TextureSheetParticle {

  public static final float SIZE = 0.15F;

  protected ResonancePulseParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
    super(level, x, y, z);

    xd = xSpeed;
    yd = ySpeed;
    zd = zSpeed;
    friction = 1.0F;
    gravity = 0.0F;
    hasPhysics = false;
    lifetime = ResonanceEffects.TRAVEL_TICKS;
    quadSize = SIZE;
    setColor(ResonanceEffects.PURPLE.x() + 0.2F, ResonanceEffects.PURPLE.y() + 0.2F, Math.min(1.0F, ResonanceEffects.PURPLE.z() + 0.2F));
    pickSprite(sprites);
  }

  @Override
  public void tick() {

    super.tick();

    if (removed) {

      return;
    }

    level.addParticle(ResonanceEffects.DUST, x, y, z, 0.0, 0.0, 0.0);
  }

  @Override
  public ParticleRenderType getRenderType() {

    return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
  }

  @Override
  protected int getLightColor(float partialTick) {

    return LightTexture.FULL_BRIGHT;
  }

  public static class Provider implements ParticleProvider<SimpleParticleType> {

    private final SpriteSet sprites;

    public Provider(SpriteSet sprites) {

      this.sprites = sprites;
    }

    @Override
    public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {

      return new ResonancePulseParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites);
    }
  }
}
