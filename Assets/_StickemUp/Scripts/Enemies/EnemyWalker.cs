using UnityEngine;

namespace StickemUp.Enemies
{
    [RequireComponent(typeof(Rigidbody2D))]
    public class EnemyWalker : MonoBehaviour
    {
        [SerializeField] private float moveSpeed = 1.5f;
        [SerializeField] private int startDirection = -1;

        private Rigidbody2D body;
        private int direction;

        private void Awake()
        {
            body = GetComponent<Rigidbody2D>();
            direction = startDirection == 0 ? -1 : (startDirection < 0 ? -1 : 1);
        }

        private void FixedUpdate()
        {
            if (body == null)
            {
                return;
            }

            Vector2 velocity = body.linearVelocity;
            velocity.x = direction * moveSpeed;
            body.linearVelocity = velocity;

            if (direction < 0)
            {
                SetFacing(false);
            }
            else if (direction > 0)
            {
                SetFacing(true);
            }
        }

        private void OnCollisionEnter2D(Collision2D collision)
        {
            if (collision.collider != null && !collision.collider.isTrigger)
            {
                direction = -direction;
            }
        }

        private void SetFacing(bool faceRight)
        {
            Vector3 scale = transform.localScale;
            float xScale = Mathf.Abs(scale.x);
            scale.x = faceRight ? xScale : -xScale;
            transform.localScale = scale;
        }
    }
}
