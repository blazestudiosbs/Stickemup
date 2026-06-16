using StickemUp.Core;
using UnityEngine;

namespace StickemUp.Combat
{
    [RequireComponent(typeof(Rigidbody2D))]
    public class Projectile2D : MonoBehaviour
    {
        [SerializeField] private float lifetime = 3f;

        private Rigidbody2D body;
        private Vector2 direction = Vector2.right;
        private float speed = 10f;
        private int damage = 1;
        private GameObject owner;

        private void Awake()
        {
            body = GetComponent<Rigidbody2D>();
            Destroy(gameObject, lifetime);
        }

        private void FixedUpdate()
        {
            if (body == null)
            {
                return;
            }

            body.linearVelocity = direction * speed;
        }

        public void Initialize(Vector2 fireDirection, float projectileSpeed, int projectileDamage, GameObject projectileOwner)
        {
            direction = fireDirection.sqrMagnitude > 0f ? fireDirection.normalized : Vector2.right;
            speed = projectileSpeed;
            damage = projectileDamage;
            owner = projectileOwner;

            if (body == null)
            {
                body = GetComponent<Rigidbody2D>();
            }

            body.linearVelocity = direction * speed;
        }

        private void OnTriggerEnter2D(Collider2D other)
        {
            HandleImpact(other);
        }

        private void OnCollisionEnter2D(Collision2D collision)
        {
            HandleImpact(collision.collider);
        }

        private void HandleImpact(Collider2D other)
        {
            if (other == null || IsOwnerOrChild(other.transform))
            {
                return;
            }

            Health2D health = other.GetComponentInParent<Health2D>();
            if (health != null)
            {
                health.Damage(damage);
            }

            Destroy(gameObject);
        }

        private bool IsOwnerOrChild(Transform target)
        {
            if (owner == null || target == null)
            {
                return false;
            }

            return target == owner.transform || target.IsChildOf(owner.transform);
        }
    }
}
