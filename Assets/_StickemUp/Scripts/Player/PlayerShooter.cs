using StickemUp.Combat;
using UnityEngine;

namespace StickemUp.Player
{
    public class PlayerShooter : MonoBehaviour
    {
        [SerializeField] private Projectile2D projectilePrefab;
        [SerializeField] private Transform firePoint;
        [SerializeField] private float projectileSpeed = 10f;
        [SerializeField] private int projectileDamage = 1;
        [SerializeField] private float fireCooldown = 0.2f;

        private float nextFireTime;
        private bool fireRequested;

        private void Update()
        {
            if (Input.GetButtonDown("Fire1") || Input.GetKeyDown(KeyCode.J) || Input.GetKeyDown(KeyCode.LeftControl))
            {
                FireRequested();
            }

            if (fireRequested)
            {
                TryFire();
                fireRequested = false;
            }
        }

        public void FireRequested()
        {
            fireRequested = true;
        }

        public void TryFire()
        {
            if (projectilePrefab == null || Time.time < nextFireTime)
            {
                return;
            }

            Transform spawnPoint = firePoint != null ? firePoint : transform;
            Vector2 direction = new Vector2(spawnPoint.right.x, spawnPoint.right.y);

            Projectile2D projectile = Instantiate(projectilePrefab, spawnPoint.position, spawnPoint.rotation);
            projectile.Initialize(direction, projectileSpeed, projectileDamage, gameObject);

            nextFireTime = Time.time + fireCooldown;
        }
    }
}
